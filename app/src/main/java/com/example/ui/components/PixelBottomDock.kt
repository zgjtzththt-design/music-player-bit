package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TrackEntity
import com.example.playback.PlaybackUiState
import com.example.ui.theme.PixelTheme

data class DockNavItem(
    val id: String,
    val label: String,
    val selected: Boolean,
    val selectedIcon: PixelIconType,
    val unselectedIcon: PixelIconType,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun PixelBottomDock(
    navItems: List<DockNavItem>,
    currentTrack: TrackEntity?,
    playback: PlaybackUiState,
    onExpandPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val dockShape = RoundedCornerShape(16.dp)
    val shadowOffset = 3.dp
    val selectedIndex = navItems.indexOfFirst { it.selected }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = if (colors.isPureDark) {
                        listOf(Color.Transparent, colors.skyBg, colors.skyBg)
                    } else {
                        listOf(
                            Color.Transparent,
                            colors.skyBg.copy(alpha = 0.88f),
                            colors.skyBg
                        )
                    }
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = shadowOffset, bottom = shadowOffset)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .clip(dockShape)
                    .background(colors.shadow)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(dockShape)
                    .background(colors.creamSurface)
                    .border(2.dp, colors.border, dockShape)
            ) {
                AnimatedVisibility(
                    visible = currentTrack != null,
                    enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
                ) {
                    if (currentTrack != null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            MiniPlayerContent(
                                track = currentTrack,
                                playback = playback,
                                onExpand = onExpandPlayer,
                                onTogglePlayPause = onTogglePlayPause,
                                onSkipNext = onSkipNext,
                                onSkipPrevious = onSkipPrevious
                            )
                            HorizontalDivider(thickness = 2.dp, color = colors.border)
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    val count = navItems.size.coerceAtLeast(1)
                    val gap = 4.dp
                    val tabWidth = (maxWidth - gap * (count - 1)) / count
                    val tabShape = RoundedCornerShape(11.dp)

                    if (selectedIndex >= 0) {
                        val indicatorX by animateDpAsState(
                            targetValue = (tabWidth + gap) * selectedIndex,
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "dock_indicator_x"
                        )
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorX)
                                .width(tabWidth)
                                .height(54.dp)
                                .clip(tabShape)
                                .background(colors.cyanLight)
                                .border(
                                    width = 1.5.dp,
                                    color = if (colors.isDark) colors.cyan else colors.border,
                                    shape = tabShape
                                )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        navItems.forEach { item ->
                            PixelDockTabItem(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PixelDockTabItem(
    item: DockNavItem,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val tabShape = RoundedCornerShape(11.dp)
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.90f)
    val blurTap = LocalBlurTapEffect.current
    val iconScale by animateFloatAsState(
        targetValue = if (item.selected) 1.15f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_scale"
    )
    val iconJumpY by animateDpAsState(
        targetValue = if (item.selected) (-1.5).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_jump"
    )
    val tintColor by animateColorAsState(
        targetValue = when {
            colors.isPureDark -> if (item.selected) colors.onAccent else colors.ink
            item.selected && colors.isDark -> colors.cyan
            item.selected -> colors.ink
            else -> colors.mutedText
        },
        animationSpec = tween(durationMillis = 180),
        label = "dock_item_tint"
    )

    val view = LocalView.current
    Column(
        modifier = modifier
            .testTag(item.testTag)
            .pixelTapGlow(recoil.pressDepth, blurTap, cornerRadius = 11.dp)
            .graphicsLayer {
                scaleX = recoil.scale
                scaleY = recoil.scale
            }
            .minimumInteractiveComponentSize()
            .height(54.dp)
            .clip(tabShape)
            .clickable(
                interactionSource = recoil.interactionSource,
                indication = ripple(),
                onClick = {
                    view.performPixelTickHaptic()
                    item.onClick()
                }
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedContent(
            targetState = item.selected,
            transitionSpec = {
                (scaleIn(animationSpec = tween(160), initialScale = 0.72f) + fadeIn(tween(140)))
                    .togetherWith(scaleOut(animationSpec = tween(110), targetScale = 0.72f) + fadeOut(tween(100)))
            },
            label = "dock_tab_icon"
        ) { selected ->
            PixelIcon(
                type = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = tintColor,
                modifier = Modifier
                    .size(21.dp)
                    .offset(y = iconJumpY)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Normal,
            color = tintColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
