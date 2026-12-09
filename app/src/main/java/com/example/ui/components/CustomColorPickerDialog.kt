package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.SilkscreenFontFamily
import kotlin.math.roundToInt

@Composable
fun CustomColorPickerDialog(
    title: String,
    initialColor: Color,
    defaultColor: Color,
    quickPalette: List<Color>,
    onDismiss: () -> Unit,
    onApplyColor: (Int?) -> Unit
) {
    val colors = PixelTheme.colors
    val view = LocalView.current

    val initialArgb = initialColor.toArgb()
    var red by remember(initialArgb) { mutableIntStateOf((initialArgb shr 16) and 0xFF) }
    var green by remember(initialArgb) { mutableIntStateOf((initialArgb shr 8) and 0xFF) }
    var blue by remember(initialArgb) { mutableIntStateOf(initialArgb and 0xFF) }

    val selectedColor = Color(red = red, green = green, blue = blue, alpha = 255)
    val hexString = remember(red, green, blue) {
        String.format("#%02X%02X%02X", red, green, blue)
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
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("custom_color_picker_dialog")
                    .clip(shape)
                    .background(if (colors.isPureDark) colors.pureBlack else colors.surfaceCard)
                    .border(2.dp, colors.border, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        fontFamily = SilkscreenFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    PixelBadge(
                        text = hexString,
                        containerColor = if (colors.isPureDark) colors.pureWhite else colors.cyanLight,
                        contentColor = if (colors.isPureDark) colors.pureBlack else colors.ink
                    )
                }

                // Original vs Selected Color Comparison Preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (colors.isPureDark) colors.pureBlack else colors.folderSurface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(defaultColor)
                                .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                        )
                        Text(
                            text = stringResource(R.string.bw_picker_preview_default),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(selectedColor)
                                .border(2.dp, colors.cyan, RoundedCornerShape(10.dp))
                        )
                        Text(
                            text = stringResource(R.string.bw_picker_preview_selected),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.ink
                        )
                    }
                }

                // Quick Swatch Strip inside Dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    quickPalette.forEach { preset ->
                        val presetArgb = preset.toArgb()
                        val isMatch = presetArgb == selectedColor.toArgb()
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(preset)
                                .border(
                                    width = if (isMatch) 2.5.dp else 1.5.dp,
                                    color = if (isMatch) colors.cyan else colors.border,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(),
                                    onClick = {
                                        view.performPixelTickHaptic()
                                        red = (presetArgb shr 16) and 0xFF
                                        green = (presetArgb shr 8) and 0xFF
                                        blue = presetArgb and 0xFF
                                    }
                                )
                        )
                    }
                }

                // RGB Sliders
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RgbChannelSlider(
                        label = "R",
                        value = red,
                        accent = Color(0xFFFF5A6E),
                        onValueChange = { red = it }
                    )
                    RgbChannelSlider(
                        label = "G",
                        value = green,
                        accent = Color(0xFF06D6A0),
                        onValueChange = { green = it }
                    )
                    RgbChannelSlider(
                        label = "B",
                        value = blue,
                        accent = Color(0xFF00B8D9),
                        onValueChange = { blue = it }
                    )
                }

                // Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelButton(
                        text = stringResource(R.string.bw_picker_reset_default),
                        icon = PixelIconType.CLEAR,
                        onClick = {
                            view.performPixelTickHaptic()
                            onApplyColor(null)
                        },
                        containerColor = if (colors.isPureDark) colors.pureBlack else colors.folderSurface,
                        contentColor = if (colors.isPureDark) colors.pureWhite else colors.ink,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_reset_default_btn")
                    )
                    PixelButton(
                        text = stringResource(R.string.bw_picker_apply),
                        icon = PixelIconType.CHECK,
                        onClick = {
                            view.performPixelTapHaptic()
                            onApplyColor(selectedColor.toArgb())
                        },
                        containerColor = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                        contentColor = if (colors.isPureDark) colors.pureBlack else colors.onAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_apply_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun RgbChannelSlider(
    label: String,
    value: Int,
    accent: Color,
    onValueChange: (Int) -> Unit
) {
    val colors = PixelTheme.colors
    val effectiveAccent = if (colors.isPureDark) colors.pureWhite else accent
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            fontFamily = SilkscreenFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = effectiveAccent
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = effectiveAccent,
                activeTrackColor = effectiveAccent,
                inactiveTrackColor = colors.border.copy(alpha = 0.25f)
            ),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.size(2.dp))
        Text(
            text = value.toString().padStart(3, '0'),
            fontFamily = SilkscreenFontFamily,
            fontSize = 11.sp,
            color = colors.ink
        )
    }
}
