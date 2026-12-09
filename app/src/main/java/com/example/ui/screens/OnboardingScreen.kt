package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelIconType
import com.example.ui.components.pixelAtmosphericBackground
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.DarkSkyBg
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelSkyBg
import com.example.ui.theme.PixelSurfaceCard
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilkscreenFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class OnboardingSparkle(
    val id: Int,
    val nx: Float,
    val ny: Float,
    val vx: Float,
    val vy: Float,
    val colorIndex: Int,
    val bornAt: Float
)

@Composable
fun OnboardingScreen(
    selectedLanguage: AppLanguage,
    selectedThemeMode: AppThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val layoutDir = LocalLayoutDirection.current
    var currentStep by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = currentStep > 0) {
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_ambient")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .pixelAtmosphericBackground()
    ) {
        // Ambient drifting 8-bit background canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = 10.dp.toPx()
            val accentA = if (colors.isPureDark) colors.pureWhite else colors.cyan
            val accentB = if (colors.isPureDark) colors.pureWhite else colors.coral
            val accentC = if (colors.isPureDark) colors.pureWhite else colors.yellow
            val accentD = if (colors.isPureDark) colors.pureWhite else colors.mint
            val palette = listOf(accentA, accentB, accentC, accentD)

            // Subtle floating pixel stars & music squares
            for (i in 0 until 14) {
                val baseX = ((i * 73 + 19) % 92 + 4) / 100f * size.width
                val baseY = ((i * 59 + 11) % 88 + 6) / 100f * size.height
                val driftY = sin(ambientPhase + i * 0.8f) * grid * 1.4f
                val driftX = cos(ambientPhase * 0.7f + i * 0.5f) * grid * 0.6f
                val px = ((baseX + driftX) / grid).roundToInt() * grid
                val py = ((baseY + driftY) / grid).roundToInt() * grid
                val twinkle = 0.14f + 0.14f * ((sin(ambientPhase * 2f + i) + 1f) * 0.5f)
                val c = palette[i % palette.size].copy(alpha = if (colors.isPureDark) twinkle * 0.7f else twinkle)

                if (i % 3 == 0) {
                    // Mini 8-bit plus sparkle
                    drawRect(c, Offset(px, py - grid * 0.6f), Size(grid * 0.55f, grid * 1.75f))
                    drawRect(c, Offset(px - grid * 0.6f, py), Size(grid * 1.75f, grid * 0.55f))
                } else {
                    drawRect(c, Offset(px, py), Size(grid * 0.8f, grid * 0.8f))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Step Bar
                OnboardingTopBar(
                    currentStep = currentStep,
                    onBack = { currentStep = (currentStep - 1).coerceAtLeast(0) },
                    onSkip = onComplete
                )

                Spacer(modifier = Modifier.height(10.dp))

                val dirSign = if (layoutDir == LayoutDirection.Rtl) -1 else 1
                AnimatedContent(
                    targetState = currentStep,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        val forward = targetState > initialState
                        val enterSign = if (forward) dirSign else -dirSign
                        val exitSign = -enterSign
                        (slideInHorizontally(
                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                            initialOffsetX = { (it * 0.35f * enterSign).toInt() }
                        ) + fadeIn(tween(260)) + scaleIn(
                            initialScale = 0.96f,
                            animationSpec = tween(300)
                        )).togetherWith(
                            slideOutHorizontally(
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                targetOffsetX = { (it * 0.30f * exitSign).toInt() }
                            ) + fadeOut(tween(180)) + scaleOut(
                                targetScale = 0.96f,
                                animationSpec = tween(240)
                            )
                        )
                    },
                    label = "onboarding_step_transition"
                ) { step ->
                    when (step) {
                        0 -> WelcomeHiStep(
                            ambientPhase = ambientPhase,
                            onContinue = { currentStep = 1 }
                        )
                        1 -> LanguageSetupStep(
                            ambientPhase = ambientPhase,
                            selectedLanguage = selectedLanguage,
                            onSelectLanguage = onSelectLanguage,
                            onContinue = { currentStep = 2 }
                        )
                        else -> ThemeSetupStep(
                            ambientPhase = ambientPhase,
                            selectedThemeMode = selectedThemeMode,
                            onSelectThemeMode = onSelectThemeMode,
                            onFinish = onComplete
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    currentStep: Int,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    val colors = PixelTheme.colors
    val blurTap = LocalBlurTapEffect.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (currentStep > 0) {
            PixelIconButton(
                icon = PixelIconType.ARROW_BACK,
                contentDescription = stringResource(R.string.cd_onboarding_back),
                onClick = onBack,
                containerColor = colors.surfaceCard,
                iconTint = colors.ink,
                modifier = Modifier.testTag("onboarding_back_btn")
            )
        } else {
            // Step pill badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.creamSurface)
                    .border(2.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.onboarding_step_format, currentStep + 1),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Animated 3-step indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (idx in 0..2) {
                val active = idx == currentStep
                val completed = idx < currentStep
                val dotWidth by animateDpAsState(
                    targetValue = if (active) 28.dp else 10.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "step_dot_width"
                )
                val dotColor by animateColorAsState(
                    targetValue = when {
                        colors.isPureDark && (active || completed) -> colors.pureWhite
                        colors.isPureDark -> colors.pureBlack
                        active -> colors.cyan
                        completed -> colors.mint
                        else -> colors.surfaceCard
                    },
                    animationSpec = tween(220),
                    label = "step_dot_color"
                )
                Box(
                    modifier = Modifier
                        .height(10.dp)
                        .width(dotWidth)
                        .clip(RoundedCornerShape(5.dp))
                        .background(dotColor)
                        .border(1.8.dp, colors.border, RoundedCornerShape(5.dp))
                )
            }
        }

        if (currentStep == 0) {
            val skipRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
            val skipShape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .testTag("onboarding_skip_btn")
                    .pixelTapGlow(skipRecoil.pressDepth, blurTap, cornerRadius = 10.dp)
                    .graphicsLayer {
                        scaleX = skipRecoil.scale
                        scaleY = skipRecoil.scale
                    }
                    .minimumInteractiveComponentSize()
                    .clip(skipShape)
                    .background(colors.surfaceCard)
                    .border(2.dp, colors.border, skipShape)
                    .clickable(
                        interactionSource = skipRecoil.interactionSource,
                        indication = ripple(),
                        onClick = onSkip
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.onboarding_skip_btn),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.creamSurface)
                    .border(2.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.onboarding_step_format, currentStep + 1),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WelcomeHiStep(
    ambientPhase: Float,
    onContinue: () -> Unit
) {
    val colors = PixelTheme.colors
    val blurTap = LocalBlurTapEffect.current
    val scope = rememberCoroutineScope()
    val letters = remember { "PixelBeat".toList() }

    // Staggered entrance animatables for each letter in "PixelBeat" + "HI!"
    val letterEntries = remember { List(letters.size) { Animatable(0f) } }
    val hiBadgePop = remember { Animatable(0f) }
    val tapBounceAnim = remember { Animatable(0f) }

    val sparkles = remember { mutableStateListOf<OnboardingSparkle>() }
    var nextSparkleId by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var paletteShift by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        letters.indices.forEach { idx ->
            launch {
                delay(idx * 50L)
                letterEntries[idx].animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.45f,
                        stiffness = 380f
                    )
                )
            }
        }
        delay(letters.size * 50L + 80L)
        hiBadgePop.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.40f,
                stiffness = 400f
            )
        )
    }

    LaunchedEffect(Unit) {
        val startNanos = System.nanoTime()
        while (true) {
            delay(16L)
            elapsedSec = (System.nanoTime() - startNanos) / 1_000_000_000f
            sparkles.removeAll { elapsedSec - it.bornAt > 1.15f }
        }
    }

    fun triggerConsoleJump(shiftColors: Boolean = false) {
        if (shiftColors) paletteShift = (paletteShift + 1) % 4
        val now = elapsedSec
        repeat(14) {
            val angle = Random.nextFloat() * (2f * PI).toFloat()
            val speed = 0.28f + Random.nextFloat() * 0.48f
            sparkles.add(
                OnboardingSparkle(
                    id = nextSparkleId++,
                    nx = 0.5f + (Random.nextFloat() - 0.5f) * 0.30f,
                    ny = 0.45f + (Random.nextFloat() - 0.5f) * 0.20f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.18f,
                    colorIndex = (nextSparkleId + paletteShift) % 4,
                    bornAt = now
                )
            )
        }
        scope.launch {
            tapBounceAnim.snapTo(1f)
            tapBounceAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.42f,
                    stiffness = 380f
                )
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "welcome_console_anim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "console_wave"
    )
    val hiWiggle by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hi_wiggle"
    )
    val cursorBlink by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_blink"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Handheld 8-Bit Pocket Console Chassis
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 5.dp, bottom = 5.dp)
        ) {
            // Hard Pixel Offset Shadow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 5.dp, y = 5.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 42.dp))
                    .background(colors.shadow)
            )

            // Main Console Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_welcome_stage")
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 42.dp))
                    .background(colors.creamSurface)
                    .border(
                        width = 2.5.dp,
                        color = colors.border,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 42.dp)
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Console Top Bezel Accent Lines + Power LED
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val ledOn = cursorBlink > 0.3f
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(
                                    when {
                                        colors.isPureDark -> if (ledOn) colors.pureWhite else colors.pureBlack
                                        ledOn -> colors.coral
                                        else -> colors.coralLight
                                    }
                                )
                                .border(1.5.dp, colors.border)
                        )
                        Text(
                            text = "8-BIT AUDIO DECK",
                            fontFamily = SilkscreenFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.mutedText
                        )
                    }
                    // Tiny pixel battery bars
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(3) { idx ->
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(10.dp)
                                    .background(
                                        when {
                                            colors.isPureDark -> colors.pureWhite
                                            idx == 0 -> colors.cyan
                                            idx == 1 -> colors.mint
                                            else -> colors.yellow
                                        }
                                    )
                                    .border(1.dp, colors.border)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dark CRT Pixel Screen Bezel
                val screenBg = if (colors.isPureDark) colors.pureBlack else Color(0xFF0E1726)
                val screenInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (colors.isPureDark) colors.pureBlack else Color(0xFF1F2A3C))
                        .border(2.5.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(screenBg)
                            .border(2.dp, if (colors.isPureDark) colors.pureWhite else Color(0xFF334766), RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = screenInteraction,
                                indication = null,
                                onClick = { triggerConsoleJump(shiftColors = true) }
                            )
                            .padding(horizontal = 12.dp, vertical = 16.dp)
                    ) {
                        // CRT Scanlines + Pixel Mascot Sprite + Spectrum + Sparkles Canvas
                        Canvas(modifier = Modifier.matchParentSize()) {
                            // Subtle retro CRT scanlines
                            val scanStep = 4.dp.toPx()
                            var y = 0f
                            while (y < size.height) {
                                drawRect(
                                    color = Color.White.copy(alpha = if (colors.isPureDark) 0.04f else 0.03f),
                                    topLeft = Offset(0f, y),
                                    size = Size(size.width, 1.dp.toPx())
                                )
                                y += scanStep
                            }

                            // Bottom 8-bit equalizer pixel blocks inside CRT
                            val cell = 5.dp.toPx()
                            val cols = ((size.width - cell * 2) / (cell * 1.8f)).toInt().coerceIn(8, 22)
                            val totalW = cols * cell * 1.8f
                            val startX = (size.width - totalW) / 2f
                            val baseY = size.height - cell * 0.4f
                            val crtColors = if (colors.isPureDark) {
                                listOf(colors.pureWhite)
                            } else {
                                listOf(DarkCyan, colors.mint, colors.yellow, colors.coral)
                            }
                            for (c in 0 until cols) {
                                val amp = 0.25f + 0.75f * ((sin(wavePhase * 1.7f + c * 0.55f) + 1f) * 0.5f)
                                val blocks = (amp * 4f).roundToInt().coerceIn(1, 4)
                                val barColor = crtColors[(c + paletteShift) % crtColors.size].copy(alpha = 0.45f)
                                for (b in 0 until blocks) {
                                    drawRect(
                                        color = barColor,
                                        topLeft = Offset(startX + c * cell * 1.8f, baseY - b * cell * 1.25f),
                                        size = Size(cell * 1.2f, cell * 0.9f)
                                    )
                                }
                            }

                            // Burst pixel sparkles on tap
                            val spSize = 6.dp.toPx()
                            sparkles.forEach { sp ->
                                val age = (elapsedSec - sp.bornAt).coerceIn(0f, 1.15f)
                                val life = 1f - (age / 1.15f)
                                val cx = (sp.nx + sp.vx * age) * size.width
                                val cy = (sp.ny + sp.vy * age + 0.22f * age * age) * size.height
                                drawRect(
                                    color = crtColors[sp.colorIndex % crtColors.size].copy(alpha = life),
                                    topLeft = Offset(cx - spSize / 2f, cy - spSize / 2f),
                                    size = Size(spSize * life.coerceAtLeast(0.4f), spSize * life.coerceAtLeast(0.4f))
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top-left "HI!" arcade terminal prompt & Pixel Beat Mascot Sprite
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Bouncing "HI! >_" CRT Terminal Prompt
                                    val hiScale = hiBadgePop.value * (1f + tapBounceAnim.value * 0.16f)
                                    Row(
                                        modifier = Modifier
                                            .graphicsLayer {
                                                scaleX = hiScale.coerceAtLeast(0.01f)
                                                scaleY = hiScale.coerceAtLeast(0.01f)
                                                rotationZ = hiWiggle
                                                alpha = hiBadgePop.value.coerceIn(0f, 1f)
                                            }
                                            .background(if (colors.isPureDark) colors.pureWhite else colors.yellow)
                                            .border(1.8.dp, if (colors.isPureDark) colors.pureWhite else colors.pureBlack)
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "HI!",
                                            fontFamily = SilkscreenFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = colors.pureBlack
                                        )
                                        Text(
                                            text = "_",
                                            fontFamily = SilkscreenFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = colors.pureBlack.copy(alpha = if (cursorBlink > 0.5f) 1f else 0.15f)
                                        )
                                    }

                                    // Mini Pixel Equalizer Bars inside CRT header
                                    PixelEqualizerBars(
                                        isPlaying = true,
                                        barCount = 5,
                                        modifier = Modifier.size(width = 26.dp, height = 16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Animated 12x10 Pixel Boombox / Cat Mascot Sprite drawn pixel-by-pixel
                                val spriteHop = -kotlin.math.abs(sin(wavePhase * 1.2f)) * 7f - tapBounceAnim.value * 16f
                                Box(
                                    modifier = Modifier
                                        .size(width = 92.dp, height = 74.dp)
                                        .graphicsLayer {
                                            translationY = spriteHop
                                            scaleX = 1f + tapBounceAnim.value * 0.14f
                                            scaleY = 1f + tapBounceAnim.value * 0.14f
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val sprite = arrayOf(
                                            "..##....##..",
                                            ".####..####.",
                                            ".##########.",
                                            "##..####..##",
                                            "##.######.##",
                                            "############",
                                            ".##########.",
                                            "..##....##..",
                                            ".###....###."
                                        )
                                        val cols = sprite[0].length
                                        val rows = sprite.size
                                        val px = (size.width / cols).coerceAtMost(size.height / rows)
                                        val ox = (size.width - px * cols) / 2f
                                        val oy = (size.height - px * rows) / 2f

                                        val bodyColor = if (colors.isPureDark) {
                                            colors.pureWhite
                                        } else {
                                            listOf(DarkCyan, colors.coral, colors.mint, colors.yellow)[paletteShift % 4]
                                        }
                                        val eyeColor = if (colors.isPureDark) colors.pureBlack else Color(0xFF0E1726)
                                        val noteColor = if (colors.isPureDark) colors.pureWhite else colors.yellow

                                        sprite.forEachIndexed { r, line ->
                                            line.forEachIndexed { c, ch ->
                                                if (ch == '#') {
                                                    drawRect(
                                                        color = bodyColor,
                                                        topLeft = Offset(ox + c * px, oy + r * px),
                                                        size = Size(px + 0.5f, px + 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        // Animated blinking pixel eyes
                                        val blink = cursorBlink < 0.14f
                                        if (!blink) {
                                            drawRect(eyeColor, Offset(ox + 3 * px, oy + 4 * px), Size(px, px))
                                            drawRect(eyeColor, Offset(ox + 8 * px, oy + 4 * px), Size(px, px))
                                        }
                                        // Floating pixel music note beside sprite
                                        val noteBob = sin(ambientPhase * 2f) * px * 0.7f
                                        drawRect(noteColor, Offset(ox + 12.2f * px, oy + 0.5f * px + noteBob), Size(px * 0.8f, px * 2.4f))
                                        drawRect(noteColor, Offset(ox + 12.2f * px, oy + 0.5f * px + noteBob), Size(px * 1.8f, px * 0.8f))
                                        drawRect(noteColor, Offset(ox + 11.4f * px, oy + 2.2f * px + noteBob), Size(px * 1.4f, px * 1.1f))
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Kinetic PixelBeat Wordmark inside CRT
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val crtPalette = if (colors.isPureDark) {
                                        listOf(colors.pureWhite)
                                    } else {
                                        listOf(
                                            colors.pureWhite,
                                            DarkCyan,
                                            colors.pureWhite,
                                            colors.coral,
                                            colors.pureWhite,
                                            DarkCyan,
                                            colors.yellow,
                                            colors.mint,
                                            colors.coral
                                        )
                                    }
                                    letters.forEachIndexed { idx, ch ->
                                        val entry = letterEntries[idx].value
                                        val wave = sin(wavePhase - idx * 0.55f)
                                        val yWave = wave * 6.5f - tapBounceAnim.value * (13f - idx * 0.7f)
                                        val rotWave = wave * 4f
                                        val letterScale = entry * (1f + 0.07f * wave + tapBounceAnim.value * 0.12f)
                                        val charColor = crtPalette[(idx + paletteShift) % crtPalette.size]

                                        Text(
                                            text = ch.toString(),
                                            fontFamily = SilkscreenFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 25.sp,
                                            color = charColor,
                                            modifier = Modifier
                                                .graphicsLayer {
                                                    translationY = yWave + (1f - entry) * 28f
                                                    scaleX = letterScale.coerceAtLeast(0.01f)
                                                    scaleY = letterScale.coerceAtLeast(0.01f)
                                                    rotationZ = rotWave
                                                    alpha = entry.coerceIn(0f, 1f)
                                                }
                                                .padding(horizontal = 0.5.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(R.string.onboarding_tap_sparkle_hint),
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 10.sp,
                                color = if (colors.isPureDark) colors.pureWhite.copy(alpha = 0.8f) else DarkCyan,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.onboarding_welcome_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Retro Console Controls Row (D-Pad + Speaker Dots + A/B Buttons)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Tactile Pixel D-Pad (tapping makes sprite & letters jump!)
                        val dpadRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.90f)
                        Box(
                            modifier = Modifier
                                .testTag("onboarding_dpad_btn")
                                .pixelTapGlow(dpadRecoil.pressDepth, blurTap, cornerRadius = 10.dp)
                                .graphicsLayer {
                                    scaleX = dpadRecoil.scale
                                    scaleY = dpadRecoil.scale
                                }
                                .minimumInteractiveComponentSize()
                                .size(62.dp)
                                .clickable(
                                    interactionSource = dpadRecoil.interactionSource,
                                    indication = ripple(bounded = false),
                                    onClick = { triggerConsoleJump(shiftColors = true) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val dpadColor = if (colors.isPureDark) colors.pureWhite else colors.ink
                            // Horizontal arm
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(dpadColor)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(3.dp))
                            )
                            // Vertical arm
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(dpadColor)
                                    .border(1.5.dp, colors.border, RoundedCornerShape(3.dp))
                            )
                            // Center pixel dimple
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(if (colors.isPureDark) colors.pureBlack else colors.surfaceCard)
                            )
                        }

                        // Retro Diagonal Speaker Grille Pixel Slots
                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            repeat(3) { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    repeat(3) { col ->
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .background(
                                                    if ((row + col) % 2 == 0) colors.border else colors.mutedText.copy(alpha = 0.45f)
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        // Retro B & A Arcade Buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.88f)
                            val bBg = if (colors.isPureDark) colors.pureBlack else colors.yellow
                            val bFg = if (colors.isPureDark) colors.pureWhite else PixelInk
                            Box(
                                modifier = Modifier
                                    .testTag("onboarding_b_btn")
                                    .pixelTapGlow(bRecoil.pressDepth, blurTap, cornerRadius = 12.dp)
                                    .graphicsLayer {
                                        scaleX = bRecoil.scale
                                        scaleY = bRecoil.scale
                                    }
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bBg)
                                    .border(2.dp, colors.border, RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = bRecoil.interactionSource,
                                        indication = ripple(),
                                        onClick = { triggerConsoleJump(shiftColors = true) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "B",
                                    fontFamily = SilkscreenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = bFg
                                )
                            }

                            val aRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.88f)
                            val aBg = if (colors.isPureDark) colors.pureWhite else colors.coral
                            val aFg = if (colors.isPureDark) colors.pureBlack else colors.pureWhite
                            Box(
                                modifier = Modifier
                                    .testTag("onboarding_a_btn")
                                    .pixelTapGlow(aRecoil.pressDepth, blurTap, cornerRadius = 12.dp)
                                    .graphicsLayer {
                                        scaleX = aRecoil.scale
                                        scaleY = aRecoil.scale
                                    }
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(aBg)
                                    .border(2.dp, colors.border, RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = aRecoil.interactionSource,
                                        indication = ripple(),
                                        onClick = onContinue
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "A",
                                    fontFamily = SilkscreenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = aFg
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Draggable Bottom Pixel Slider Track (Black empty path)
        PixelSlideActionBar(
            knobText = stringResource(R.string.onboarding_slide_knob_next),
            hintText = stringResource(R.string.onboarding_slide_hint),
            icon = PixelIconType.PLAY,
            knobColor = if (colors.isPureDark) colors.pureWhite else colors.cyan,
            knobContentColor = if (colors.isPureDark) colors.pureBlack else colors.onAccent,
            ambientPhase = ambientPhase,
            onTriggered = onContinue,
            modifier = Modifier.testTag("onboarding_next_btn")
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun LanguageSetupStep(
    ambientPhase: Float,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    val colors = PixelTheme.colors
    val blurTap = LocalBlurTapEffect.current

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Pixel Globe + Rotating Greeting Banner Card
            PixelCard(
                containerColor = colors.creamSurface,
                borderWidth = 2.5.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Animated 8-bit Pixel Globe Box
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (colors.isPureDark) colors.pureBlack else colors.cyanLight)
                            .border(2.dp, colors.border, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(46.dp)) {
                            val grid = size.width / 8f
                            val mainColor = if (colors.isPureDark) colors.pureWhite else colors.cyan
                            val accentColor = if (colors.isPureDark) colors.pureWhite else colors.ink
                            val globeRows = arrayOf(
                                "..####..",
                                ".######.",
                                "########",
                                "########",
                                "########",
                                "########",
                                ".######.",
                                "..####.."
                            )
                            val meridianCol = ((ambientPhase / (2f * PI.toFloat())) * 6f).toInt() % 6 + 1
                            globeRows.forEachIndexed { r, row ->
                                row.forEachIndexed { c, ch ->
                                    if (ch == '#') {
                                        val isLatitude = r == 2 || r == 5
                                        val isMeridian = c == meridianCol
                                        drawRect(
                                            color = if (isLatitude || isMeridian) accentColor else mainColor,
                                            topLeft = Offset(c * grid, r * grid),
                                            size = Size(grid * 0.92f, grid * 0.92f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.onboarding_lang_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.onboarding_lang_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                }
            }

            // 4 Distinctive Full-Width Tactile Language Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val badgeColors = listOf(colors.cyan, colors.mint, colors.yellow, colors.coral)
                AppLanguage.entries.forEachIndexed { index, lang ->
                    val selected = selectedLanguage == lang
                    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.95f)
                    val shape = RoundedCornerShape(12.dp)
                    val shadowOffset = if (selected) 4.dp else 2.dp
                    val pressOffset = shadowOffset * recoil.pressDepth

                    val cardBg by animateColorAsState(
                        targetValue = when {
                            colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
                            selected -> colors.cyanLight
                            else -> colors.surfaceCard
                        },
                        animationSpec = tween(200),
                        label = "lang_page_bg"
                    )
                    val cardFg = if (colors.isPureDark && selected) colors.pureBlack else colors.ink
                    val subFg = if (colors.isPureDark && selected) colors.pureBlack else colors.mutedText
                    val badgeBg = if (colors.isPureDark) {
                        if (selected) colors.pureBlack else colors.pureWhite
                    } else {
                        badgeColors[index % badgeColors.size]
                    }
                    val badgeFg = if (colors.isPureDark) {
                        if (selected) colors.pureWhite else colors.pureBlack
                    } else {
                        PixelInk
                    }

                    Box(
                        modifier = Modifier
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_lang_${lang.code}")
                                .offset(x = pressOffset, y = pressOffset)
                                .pixelTapGlow(recoil.pressDepth, blurTap, cornerRadius = 12.dp)
                                .graphicsLayer {
                                    scaleX = recoil.scale
                                    scaleY = recoil.scale
                                }
                                .minimumInteractiveComponentSize()
                                .clip(shape)
                                .background(cardBg)
                                .border(
                                    width = if (selected) 2.5.dp else 2.dp,
                                    color = if (selected && !colors.isPureDark) colors.cyan else colors.border,
                                    shape = shape
                                )
                                .clickable(
                                    interactionSource = recoil.interactionSource,
                                    indication = ripple(),
                                    onClick = { onSelectLanguage(lang) }
                                )
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 8-Bit Pixel Language Code Badge
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badgeBg)
                                    .border(2.dp, if (colors.isPureDark && selected) colors.pureBlack else colors.border, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.code.uppercase(),
                                    fontFamily = SilkscreenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = badgeFg
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cardFg,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(
                                        if (lang.isRtl) R.string.onboarding_lang_rtl_tag
                                        else R.string.onboarding_lang_ltr_tag
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subFg
                                )
                            }

                            AnimatedVisibility(
                                visible = selected,
                                enter = scaleIn(initialScale = 0.4f, animationSpec = spring(dampingRatio = 0.5f)) + fadeIn(tween(150)),
                                exit = scaleOut(targetScale = 0.4f, animationSpec = tween(120)) + fadeOut(tween(100))
                            ) {
                                PixelIcon(
                                    type = PixelIconType.CHECK_CIRCLE,
                                    contentDescription = null,
                                    tint = if (colors.isPureDark) colors.pureBlack else colors.cyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        PixelSlideActionBar(
            knobText = stringResource(R.string.onboarding_slide_knob_next),
            hintText = stringResource(R.string.onboarding_slide_hint),
            icon = PixelIconType.PLAY,
            knobColor = if (colors.isPureDark) colors.pureWhite else colors.cyan,
            knobContentColor = if (colors.isPureDark) colors.pureBlack else colors.onAccent,
            ambientPhase = ambientPhase,
            onTriggered = onContinue,
            modifier = Modifier.testTag("onboarding_lang_next_btn")
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ThemeSetupStep(
    ambientPhase: Float,
    selectedThemeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onFinish: () -> Unit
) {
    val colors = PixelTheme.colors

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Live Mini-Deck Theme Showcase Card
            PixelCard(
                containerColor = colors.creamSurface,
                borderWidth = 2.5.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (colors.isPureDark) colors.pureWhite else colors.coralLight)
                                .border(2.dp, colors.border, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelIcon(
                                type = PixelIconType.PALETTE,
                                contentDescription = null,
                                tint = if (colors.isPureDark) colors.pureBlack else colors.coral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.onboarding_theme_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.onboarding_theme_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    }

                    // Live Miniature Player Deck Preview reacting immediately to chosen theme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.skyBg)
                            .border(2.dp, colors.border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Spinning Pixel Vinyl Icon
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .graphicsLayer {
                                    rotationZ = (ambientPhase * 180f / PI.toFloat()) % 360f
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (colors.isPureDark) colors.pureWhite else colors.cyan)
                                .border(1.8.dp, colors.border, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelIcon(
                                type = PixelIconType.MUSIC_NOTE,
                                contentDescription = null,
                                tint = if (colors.isPureDark) colors.pureBlack else colors.onAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.onboarding_theme_preview_label),
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.cyan
                            )
                            Text(
                                text = when (selectedThemeMode) {
                                    AppThemeMode.LIGHT -> stringResource(R.string.theme_light)
                                    AppThemeMode.DARK -> stringResource(R.string.theme_dark)
                                    AppThemeMode.PURE_DARK -> stringResource(R.string.theme_pure_dark)
                                    AppThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        PixelEqualizerBars(
                            isPlaying = true,
                            barCount = 5,
                            modifier = Modifier.size(width = 24.dp, height = 18.dp)
                        )
                    }
                }
            }

            // 2x2 Distinctive Pixel Theme Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OnboardingThemePreviewTile(
                        mode = AppThemeMode.LIGHT,
                        label = stringResource(R.string.theme_light),
                        subtitle = stringResource(R.string.onboarding_theme_light_desc),
                        icon = PixelIconType.SUN,
                        selected = selectedThemeMode == AppThemeMode.LIGHT,
                        onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                        tag = "onboarding_theme_light",
                        modifier = Modifier.weight(1f)
                    )
                    OnboardingThemePreviewTile(
                        mode = AppThemeMode.DARK,
                        label = stringResource(R.string.theme_dark),
                        subtitle = stringResource(R.string.onboarding_theme_dark_desc),
                        icon = PixelIconType.MOON,
                        selected = selectedThemeMode == AppThemeMode.DARK,
                        onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                        tag = "onboarding_theme_dark",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OnboardingThemePreviewTile(
                        mode = AppThemeMode.PURE_DARK,
                        label = stringResource(R.string.theme_pure_dark),
                        subtitle = stringResource(R.string.onboarding_theme_pure_dark_desc),
                        icon = PixelIconType.CONTRAST,
                        selected = selectedThemeMode == AppThemeMode.PURE_DARK,
                        onClick = { onSelectThemeMode(AppThemeMode.PURE_DARK) },
                        tag = "onboarding_theme_pure_dark",
                        modifier = Modifier.weight(1f)
                    )
                    OnboardingThemePreviewTile(
                        mode = AppThemeMode.SYSTEM,
                        label = stringResource(R.string.theme_system),
                        subtitle = stringResource(R.string.onboarding_theme_system_desc),
                        icon = PixelIconType.SPARKLE,
                        selected = selectedThemeMode == AppThemeMode.SYSTEM,
                        onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                        tag = "onboarding_theme_system",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        PixelSlideActionBar(
            knobText = stringResource(R.string.onboarding_slide_knob_go),
            hintText = stringResource(R.string.onboarding_slide_finish_hint),
            icon = PixelIconType.SPARKLE,
            knobColor = if (colors.isPureDark) colors.pureWhite else colors.mint,
            knobContentColor = if (colors.isPureDark) colors.pureBlack else PixelInk,
            ambientPhase = ambientPhase,
            onTriggered = onFinish,
            modifier = Modifier.testTag("onboarding_finish_btn")
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun OnboardingThemePreviewTile(
    mode: AppThemeMode,
    label: String,
    subtitle: String,
    icon: PixelIconType,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val blurTap = LocalBlurTapEffect.current
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.93f)
    val shape = RoundedCornerShape(12.dp)
    val shadowOffset = if (selected) 4.dp else 2.dp
    val pressOffset = shadowOffset * recoil.pressDepth

    val tileBg by animateColorAsState(
        targetValue = when {
            colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
            selected -> colors.cyanLight
            else -> colors.surfaceCard
        },
        animationSpec = tween(180),
        label = "onboard_theme_tile_bg"
    )
    val tileFg = if (colors.isPureDark && selected) colors.pureBlack else colors.ink
    val subFg = if (colors.isPureDark && selected) colors.pureBlack else colors.mutedText
    val selectedPop by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "onboard_theme_pop"
    )

    Box(
        modifier = modifier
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
                .fillMaxWidth()
                .testTag(tag)
                .offset(x = pressOffset, y = pressOffset)
                .pixelTapGlow(recoil.pressDepth, blurTap, cornerRadius = 12.dp)
                .graphicsLayer {
                    scaleX = recoil.scale * selectedPop
                    scaleY = recoil.scale * selectedPop
                }
                .minimumInteractiveComponentSize()
                .clip(shape)
                .background(tileBg)
                .border(
                    width = if (selected) 2.5.dp else 2.dp,
                    color = if (selected && !colors.isPureDark) colors.cyan else colors.border,
                    shape = shape
                )
                .clickable(
                    interactionSource = recoil.interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Illustrated 8-bit sky & horizon preview box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.8.dp, colors.border, RoundedCornerShape(8.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val px = 4.dp.toPx()
                    when (mode) {
                        AppThemeMode.LIGHT -> {
                            drawRect(PixelSkyBg)
                            // Pixel sun in corner + clouds
                            val sun = Color(0xFFFFD166)
                            drawRect(sun, Offset(px * 2.5f, px * 2f), Size(px * 3f, px * 3f))
                            drawRect(sun, Offset(px * 6.5f, px * 3f), Size(px, px))
                            drawRect(sun, Offset(px * 3.5f, px * 6f), Size(px, px))
                            // Mini light card
                            drawRect(
                                PixelSurfaceCard,
                                topLeft = Offset(size.width * 0.25f, size.height * 0.45f),
                                size = Size(size.width * 0.65f, size.height * 0.42f)
                            )
                            drawRect(
                                PixelCyan,
                                topLeft = Offset(size.width * 0.32f, size.height * 0.58f),
                                size = Size(size.width * 0.24f, size.height * 0.16f)
                            )
                        }
                        AppThemeMode.DARK -> {
                            drawRect(DarkSkyBg)
                            // Pixel moon & twinkling stars
                            drawRect(DarkCyan, Offset(px * 3f, px * 2f), Size(px * 2f, px * 3f))
                            drawRect(DarkCyan, Offset(px * 4f, px * 2f), Size(px * 2f, px))
                            drawRect(DarkCyan, Offset(px * 4f, px * 4f), Size(px * 2f, px))
                            drawRect(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.72f, px * 2f), Size(px, px))
                            drawRect(DarkCyan, Offset(size.width * 0.84f, px * 4f), Size(px, px))
                            // Mini dark card
                            drawRect(
                                DarkSurfaceCard,
                                topLeft = Offset(size.width * 0.22f, size.height * 0.48f),
                                size = Size(size.width * 0.68f, size.height * 0.40f)
                            )
                            drawRect(
                                DarkCyan,
                                topLeft = Offset(size.width * 0.30f, size.height * 0.61f),
                                size = Size(size.width * 0.26f, size.height * 0.14f)
                            )
                        }
                        AppThemeMode.PURE_DARK -> {
                            drawRect(colors.pureBlack)
                            // Monochrome pixel checkerboard strip at top
                            for (c in 0..8) {
                                if (c % 2 == 0) {
                                    drawRect(colors.pureWhite, Offset(c * px * 2f, 0f), Size(px * 2f, px * 1.5f))
                                }
                            }
                            drawRect(
                                colors.pureWhite,
                                topLeft = Offset(size.width * 0.14f, size.height * 0.36f),
                                size = Size(size.width * 0.72f, size.height * 0.48f)
                            )
                            drawRect(
                                colors.pureBlack,
                                topLeft = Offset(size.width * 0.22f, size.height * 0.52f),
                                size = Size(size.width * 0.48f, size.height * 0.16f)
                            )
                        }
                        AppThemeMode.SYSTEM -> {
                            drawRect(PixelSkyBg, size = Size(size.width * 0.5f, size.height))
                            drawRect(
                                DarkSkyBg,
                                topLeft = Offset(size.width * 0.5f, 0f),
                                size = Size(size.width * 0.5f, size.height)
                            )
                            drawRect(
                                PixelSurfaceCard,
                                topLeft = Offset(size.width * 0.12f, size.height * 0.35f),
                                size = Size(size.width * 0.38f, size.height * 0.48f)
                            )
                            drawRect(
                                DarkSurfaceCard,
                                topLeft = Offset(size.width * 0.5f, size.height * 0.35f),
                                size = Size(size.width * 0.38f, size.height * 0.48f)
                            )
                            drawRect(
                                PixelCyan,
                                topLeft = Offset(size.width * 0.20f, size.height * 0.52f),
                                size = Size(size.width * 0.20f, size.height * 0.14f)
                            )
                            drawRect(
                                DarkCyan,
                                topLeft = Offset(size.width * 0.58f, size.height * 0.52f),
                                size = Size(size.width * 0.20f, size.height * 0.14f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    PixelIcon(
                        type = icon,
                        contentDescription = null,
                        tint = when {
                            colors.isPureDark && selected -> colors.pureBlack
                            colors.isPureDark -> colors.pureWhite
                            selected -> colors.cyan
                            else -> colors.mutedText
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = tileFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = subFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(initialScale = 0.5f) + fadeIn(),
                    exit = scaleOut(targetScale = 0.5f) + fadeOut()
                ) {
                    PixelIcon(
                        type = PixelIconType.CHECK_CIRCLE,
                        contentDescription = null,
                        tint = if (colors.isPureDark) colors.pureBlack else colors.cyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PixelSlideActionBar(
    knobText: String,
    hintText: String,
    icon: PixelIconType,
    knobColor: Color,
    knobContentColor: Color,
    ambientPhase: Float,
    onTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val blurTap = LocalBlurTapEffect.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val originalLayoutDir = LocalLayoutDirection.current
    val isRtl = originalLayoutDir == LayoutDirection.Rtl
    val currentOnTriggered by rememberUpdatedState(onTriggered)
    val scope = rememberCoroutineScope()

    val trackShape = RoundedCornerShape(14.dp)
    val shadowOffset = 4.dp
    val trackHeight = 64.dp
    val trackPadding = 6.dp
    val knobHeight = trackHeight - trackPadding * 2

    val dragOffsetAnim = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var hasTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(isRtl) {
        if (!hasTriggered) {
            dragOffsetAnim.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        // Hard pixel offset shadow under black track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(trackShape)
                .background(colors.shadow)
        )

        // Empty Black Pixel Track
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(trackShape)
                .background(colors.pureBlack)
                .border(
                    width = 2.5.dp,
                    color = if (colors.isPureDark) colors.pureWhite else colors.border,
                    shape = trackShape
                )
                .padding(trackPadding)
        ) {
            val knobWidth = (maxWidth * 0.38f).coerceIn(112.dp, 144.dp)
            val maxTravelPx = with(density) { (maxWidth - knobWidth).toPx().coerceAtLeast(1f) }
            val progress = (dragOffsetAnim.value / maxTravelPx).coerceIn(0f, 1f)

            // Force physical LTR coordinates for the entire track interior so Alignment.CenterStart
            // and IntOffset(x) never double-mirror in Arabic RTL.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Animated chevrons + target slot inside the empty black track
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cell = 3.5.dp.toPx()
                        val knobPx = with(density) { knobWidth.toPx() }
                        val targetLeft = if (isRtl) 0f else size.width - knobPx
                        val targetAccent = if (colors.isPureDark) colors.pureWhite else knobColor

                        // Empty dashed landing slot at the end of the black track
                        drawRoundRect(
                            color = targetAccent.copy(alpha = 0.30f + 0.55f * progress),
                            topLeft = Offset(targetLeft + 2.dp.toPx(), 2.dp.toPx()),
                            size = Size(knobPx - 4.dp.toPx(), size.height - 4.dp.toPx()),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                        )

                        // Marching pixel chevrons along the empty track
                        val chevCount = 4
                        val zoneStart = if (isRtl) knobPx * 0.65f else knobPx * 0.95f
                        val zoneEnd = if (isRtl) size.width - knobPx * 0.95f else size.width - knobPx * 0.65f
                        val span = (zoneEnd - zoneStart).coerceAtLeast(cell * 4f)
                        val pulseIndex = ((ambientPhase / (2f * PI.toFloat())) * chevCount * 2f).toInt() % chevCount

                        for (i in 0 until chevCount) {
                            val t = (i + 0.5f) / chevCount
                            val cx = if (isRtl) zoneEnd - t * span else zoneStart + t * span
                            val cy = size.height / 2f
                            val alpha = (1f - progress * 1.4f).coerceIn(0f, 1f) *
                                if (i == pulseIndex) 0.72f else 0.24f
                            val dir = if (isRtl) -1f else 1f
                            val c = targetAccent.copy(alpha = alpha)

                            // Crisp 5-pixel chevron '>' or '<'
                            drawRect(c, Offset(cx - dir * cell, cy - cell * 2f), Size(cell, cell))
                            drawRect(c, Offset(cx, cy - cell), Size(cell, cell))
                            drawRect(c, Offset(cx + dir * cell, cy), Size(cell, cell))
                            drawRect(c, Offset(cx, cy + cell), Size(cell, cell))
                            drawRect(c, Offset(cx - dir * cell, cy + cell * 2f), Size(cell, cell))
                        }
                    }

                    // Hint label sitting inside empty track space (using physical left/right under LTR wrapper)
                    val hintAlpha = (1f - progress * 2.2f).coerceIn(0f, 0.78f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = if (isRtl) 12.dp else knobWidth + 8.dp,
                                end = if (isRtl) knobWidth + 8.dp else 12.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides originalLayoutDir) {
                            Text(
                                text = hintText,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.pureWhite.copy(alpha = hintAlpha),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Draggable Pixel Knob positioned from physical left edge (0..maxTravelPx)
                    val physicalKnobX = if (isRtl) {
                        (maxTravelPx - dragOffsetAnim.value).coerceIn(0f, maxTravelPx)
                    } else {
                        dragOffsetAnim.value.coerceIn(0f, maxTravelPx)
                    }
                    val knobShape = RoundedCornerShape(10.dp)
                    val knobScale by animateFloatAsState(
                        targetValue = if (isDragging) 0.96f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                        label = "slide_knob_scale"
                    )
                    val dragDepth = if (isDragging) (0.55f + 0.45f * progress) else 0f

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(x = physicalKnobX.roundToInt(), y = 0) }
                            .width(knobWidth)
                            .height(knobHeight)
                            .minimumInteractiveComponentSize()
                            .pixelTapGlow(dragDepth, blurTap, cornerRadius = 10.dp)
                            .graphicsLayer {
                                scaleX = knobScale
                                scaleY = knobScale
                            }
                            .clip(knobShape)
                            .background(knobColor)
                            .border(2.dp, colors.pureWhite.copy(alpha = 0.88f), knobShape)
                            .pointerInput(maxTravelPx, isRtl) {
                                detectTapGestures(
                                    onTap = {
                                        if (!hasTriggered) {
                                            scope.launch {
                                                // Playful nudge showing the user to drag along the black track
                                                dragOffsetAnim.animateTo(
                                                    targetValue = maxTravelPx * 0.16f,
                                                    animationSpec = tween(120)
                                                )
                                                dragOffsetAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.55f,
                                                        stiffness = 460f
                                                    )
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                            .pointerInput(maxTravelPx, isRtl) {
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        isDragging = true
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        if (hasTriggered) return@detectHorizontalDragGestures
                                        val signedDelta = if (isRtl) -dragAmount else dragAmount
                                        val next = (dragOffsetAnim.value + signedDelta).coerceIn(0f, maxTravelPx)
                                        scope.launch {
                                            dragOffsetAnim.snapTo(next)
                                        }
                                        if (next >= maxTravelPx * 0.82f) {
                                            hasTriggered = true
                                            isDragging = false
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            scope.launch {
                                                dragOffsetAnim.animateTo(maxTravelPx, tween(90))
                                                currentOnTriggered()
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        isDragging = false
                                        if (!hasTriggered) {
                                            if (dragOffsetAnim.value >= maxTravelPx * 0.70f) {
                                                hasTriggered = true
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                scope.launch {
                                                    dragOffsetAnim.animateTo(maxTravelPx, tween(100))
                                                    currentOnTriggered()
                                                }
                                            } else {
                                                scope.launch {
                                                    dragOffsetAnim.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = spring(
                                                            dampingRatio = 0.60f,
                                                            stiffness = 480f
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        if (!hasTriggered) {
                                            scope.launch {
                                                dragOffsetAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.60f,
                                                        stiffness = 480f
                                                    )
                                                )
                                            }
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides originalLayoutDir) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                // Pixel Grip Ridges
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(2) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(16.dp)
                                                .background(knobContentColor.copy(alpha = 0.45f))
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = knobText,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = knobContentColor,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                PixelIcon(
                                    type = icon,
                                    contentDescription = null,
                                    tint = knobContentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
