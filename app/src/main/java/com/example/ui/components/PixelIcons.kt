package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

@Composable
fun PixelIconCanvas(
    modifier: Modifier = Modifier,
    tint: Color,
    gridSize: Int = 12,
    drawPixels: DrawScope.(cell: Float) -> Unit
) {
    Canvas(modifier = modifier) {
        val cell = size.minDimension / gridSize
        val offsetX = (size.width - cell * gridSize) / 2f
        val offsetY = (size.height - cell * gridSize) / 2f
        drawContext.transform.translate(offsetX, offsetY)
        drawPixels(cell)
    }
}

@Composable
fun PixelHomeIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(5f * c, 1f * c), Size(2f * c, 1f * c))
        drawRect(tint, Offset(4f * c, 2f * c), Size(4f * c, 1f * c))
        drawRect(tint, Offset(3f * c, 3f * c), Size(6f * c, 1f * c))
        drawRect(tint, Offset(2f * c, 4f * c), Size(8f * c, 1f * c))
        for (y in 5..10) {
            drawRect(tint, Offset(2f * c, y * c), Size(8f * c, 1f * c))
        }
    }
}

@Composable
fun PixelLibraryIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(1f * c, 2f * c), Size(10f * c, 2f * c))
        drawRect(tint, Offset(2f * c, 5f * c), Size(9f * c, 2f * c))
        drawRect(tint, Offset(1f * c, 8f * c), Size(10f * c, 2f * c))
    }
}

@Composable
fun PixelPlaylistsIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(1f * c, 2f * c), Size(4f * c, 1f * c))
        drawRect(tint, Offset(1f * c, 3f * c), Size(10f * c, 8f * c))
    }
}

@Composable
fun PixelSettingsIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(5f * c, 2f * c), Size(2f * c, 8f * c))
        drawRect(tint, Offset(2f * c, 5f * c), Size(8f * c, 2f * c))
        drawRect(tint, Offset(3f * c, 3f * c), Size(6f * c, 6f * c))
    }
}

@Composable
fun PixelPlayIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 2f * c), Size(2f * c, 8f * c))
        drawRect(tint, Offset(5f * c, 3f * c), Size(2f * c, 6f * c))
        drawRect(tint, Offset(7f * c, 4f * c), Size(2f * c, 4f * c))
        drawRect(tint, Offset(9f * c, 5f * c), Size(1f * c, 2f * c))
    }
}

@Composable
fun PixelPauseIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 2f * c), Size(2f * c, 8f * c))
        drawRect(tint, Offset(7f * c, 2f * c), Size(2f * c, 8f * c))
    }
}

@Composable
fun PixelSkipNextIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 2f * c), Size(2f * c, 8f * c))
        drawRect(tint, Offset(4f * c, 3f * c), Size(2f * c, 6f * c))
        drawRect(tint, Offset(6f * c, 4f * c), Size(2f * c, 4f * c))
        drawRect(tint, Offset(8f * c, 5f * c), Size(1f * c, 2f * c))
        drawRect(tint, Offset(10f * c, 2f * c), Size(1f * c, 8f * c))
    }
}

@Composable
fun PixelSkipPreviousIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(1f * c, 2f * c), Size(1f * c, 8f * c))
        drawRect(tint, Offset(3f * c, 5f * c), Size(1f * c, 2f * c))
        drawRect(tint, Offset(4f * c, 4f * c), Size(2f * c, 4f * c))
        drawRect(tint, Offset(6f * c, 3f * c), Size(2f * c, 6f * c))
        drawRect(tint, Offset(8f * c, 2f * c), Size(2f * c, 8f * c))
    }
}

@Composable
fun PixelSearchIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 2f * c), Size(5f * c, 1f * c))
        drawRect(tint, Offset(2f * c, 3f * c), Size(1f * c, 4f * c))
        drawRect(tint, Offset(6f * c, 3f * c), Size(1f * c, 4f * c))
        drawRect(tint, Offset(2f * c, 7f * c), Size(5f * c, 1f * c))
        drawRect(tint, Offset(7f * c, 7f * c), Size(1f * c, 1f * c))
        drawRect(tint, Offset(8f * c, 8f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(10f * c, 10f * c), Size(1f * c, 1f * c))
    }
}

@Composable
fun PixelFavoriteIcon(tint: Color, modifier: Modifier = Modifier, filled: Boolean = true) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        if (filled) {
            drawRect(tint, Offset(2f * c, 2f * c), Size(3f * c, 3f * c))
            drawRect(tint, Offset(7f * c, 2f * c), Size(3f * c, 3f * c))
            drawRect(tint, Offset(1f * c, 5f * c), Size(10f * c, 3f * c))
            drawRect(tint, Offset(2f * c, 8f * c), Size(8f * c, 1f * c))
            drawRect(tint, Offset(3f * c, 9f * c), Size(6f * c, 1f * c))
            drawRect(tint, Offset(4f * c, 10f * c), Size(4f * c, 1f * c))
            drawRect(tint, Offset(5f * c, 11f * c), Size(2f * c, 1f * c))
        } else {
            drawRect(tint, Offset(2f * c, 2f * c), Size(3f * c, 1f * c))
            drawRect(tint, Offset(7f * c, 2f * c), Size(3f * c, 1f * c))
            drawRect(tint, Offset(1f * c, 3f * c), Size(1f * c, 2f * c))
            drawRect(tint, Offset(5f * c, 3f * c), Size(1f * c, 2f * c))
            drawRect(tint, Offset(10f * c, 3f * c), Size(1f * c, 2f * c))
            drawRect(tint, Offset(1f * c, 5f * c), Size(1f * c, 3f * c))
            drawRect(tint, Offset(10f * c, 5f * c), Size(1f * c, 3f * c))
            drawRect(tint, Offset(2f * c, 8f * c), Size(1f * c, 1f * c))
            drawRect(tint, Offset(9f * c, 8f * c), Size(1f * c, 1f * c))
            drawRect(tint, Offset(3f * c, 9f * c), Size(1f * c, 1f * c))
            drawRect(tint, Offset(8f * c, 9f * c), Size(1f * c, 1f * c))
            drawRect(tint, Offset(4f * c, 10f * c), Size(1f * c, 1f * c))
            drawRect(tint, Offset(7f * c, 10f * c), Size(1f * c, 1f * c))
            drawRect(tint, Offset(5f * c, 11f * c), Size(2f * c, 1f * c))
        }
    }
}

@Composable
fun PixelShuffleIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 2f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(8f * c, 2f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(5f * c, 5f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(2f * c, 8f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(8f * c, 8f * c), Size(2f * c, 2f * c))
    }
}

@Composable
fun PixelRepeatIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 3f * c), Size(6f * c, 2f * c))
        drawRect(tint, Offset(8f * c, 5f * c), Size(2f * c, 4f * c))
        drawRect(tint, Offset(3f * c, 7f * c), Size(6f * c, 2f * c))
        drawRect(tint, Offset(2f * c, 5f * c), Size(2f * c, 4f * c))
    }
}

@Composable
fun PixelSyncIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 3f * c), Size(6f * c, 2f * c))
        drawRect(tint, Offset(7f * c, 5f * c), Size(2f * c, 4f * c))
        drawRect(tint, Offset(3f * c, 7f * c), Size(6f * c, 2f * c))
        drawRect(tint, Offset(3f * c, 5f * c), Size(2f * c, 4f * c))
    }
}

@Composable
fun PixelFolderIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 3f * c), Size(4f * c, 1f * c))
        drawRect(tint, Offset(2f * c, 4f * c), Size(8f * c, 6f * c))
    }
}

@Composable
fun PixelCloudIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 5f * c), Size(6f * c, 4f * c))
        drawRect(tint, Offset(2f * c, 6f * c), Size(8f * c, 2f * c))
    }
}

@Composable
fun PixelTrashIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 2f * c), Size(6f * c, 1f * c))
        drawRect(tint, Offset(2f * c, 3f * c), Size(8f * c, 1f * c))
        drawRect(tint, Offset(3f * c, 5f * c), Size(6f * c, 6f * c))
    }
}

@Composable
fun PixelChevronDownIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 4f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(4f * c, 5f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(6f * c, 6f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(8f * c, 5f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(10f * c, 4f * c), Size(2f * c, 2f * c))
    }
}

@Composable
fun PixelBedtimeIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 2f * c), Size(5f * c, 8f * c))
    }
}

@Composable
fun PixelQueueIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 3f * c), Size(8f * c, 2f * c))
        drawRect(tint, Offset(2f * c, 6f * c), Size(8f * c, 2f * c))
        drawRect(tint, Offset(2f * c, 9f * c), Size(8f * c, 2f * c))
    }
}

@Composable
fun PixelCloseIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 2f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(4f * c, 4f * c), Size(4f * c, 4f * c))
        drawRect(tint, Offset(8f * c, 8f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(2f * c, 8f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(8f * c, 2f * c), Size(2f * c, 2f * c))
    }
}

@Composable
fun PixelMoreVertIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(5f * c, 2f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(5f * c, 5f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(5f * c, 8f * c), Size(2f * c, 2f * c))
    }
}

@Composable
fun PixelLightModeIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(4f * c, 4f * c), Size(4f * c, 4f * c))
        drawRect(tint, Offset(5f * c, 1f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(5f * c, 9f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(1f * c, 5f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(9f * c, 5f * c), Size(2f * c, 2f * c))
    }
}

@Composable
fun PixelDarkModeIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(3f * c, 2f * c), Size(6f * c, 8f * c))
    }
}

@Composable
fun PixelYouTubeIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(1f * c, 3f * c), Size(10f * c, 6f * c))
        drawRect(tint, Offset(4f * c, 5f * c), Size(4f * c, 2f * c))
    }
}

@Composable
fun PixelDownloadIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(5f * c, 2f * c), Size(2f * c, 5f * c))
        drawRect(tint, Offset(3f * c, 6f * c), Size(6f * c, 1f * c))
        drawRect(tint, Offset(4f * c, 7f * c), Size(4f * c, 1f * c))
        drawRect(tint, Offset(5f * c, 8f * c), Size(2f * c, 1f * c))
        drawRect(tint, Offset(2f * c, 10f * c), Size(8f * c, 1f * c))
    }
}

@Composable
fun PixelCheckIcon(tint: Color, modifier: Modifier = Modifier) {
    PixelIconCanvas(modifier = modifier, tint = tint) { c ->
        drawRect(tint, Offset(2f * c, 6f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(4f * c, 8f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(6f * c, 6f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(8f * c, 4f * c), Size(2f * c, 2f * c))
        drawRect(tint, Offset(10f * c, 2f * c), Size(2f * c, 2f * c))
    }
}
