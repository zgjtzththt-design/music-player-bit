package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

@Immutable
data class PixelColorPalette(
    val isDark: Boolean,
    val isPureDark: Boolean,
    val skyBg: Color,
    val skyBgGlow: Color,
    val surfaceCard: Color,
    val creamSurface: Color,
    val surfaceTint: Color,
    val ink: Color,
    val border: Color,
    val shadow: Color,
    val mutedText: Color,
    val onAccent: Color,
    val cyan: Color,
    val cyanLight: Color,
    val coral: Color,
    val coralLight: Color,
    val yellow: Color,
    val yellowLight: Color,
    val mint: Color,
    val mintLight: Color,
    val folderSurface: Color,
    val coverBg: Color,
    val coverRing: Color,
    val coverCenter: Color,
    val pureBlack: Color = PureBlack,
    val pureWhite: Color = PureWhite,
    val cardColors: List<Color>,
    val accentColors: List<Color>
)

private val LightPixelPalette = PixelColorPalette(
    isDark = false,
    isPureDark = false,
    skyBg = PixelSkyBg,
    skyBgGlow = PixelSkyGlowLight,
    surfaceCard = PixelSurfaceCard,
    creamSurface = PixelCreamSurface,
    surfaceTint = PixelSurfaceTint,
    ink = PixelInk,
    border = PixelInk,
    shadow = PixelInk,
    mutedText = PixelMutedText,
    onAccent = Color.White,
    cyan = PixelCyan,
    cyanLight = PixelCyanLight,
    coral = PixelCoral,
    coralLight = PixelCoralLight,
    yellow = PixelYellow,
    yellowLight = PixelYellowLight,
    mint = PixelMint,
    mintLight = PixelMintLight,
    folderSurface = NeutralFolderSurface,
    coverBg = NeutralCoverBg,
    coverRing = NeutralCoverRing,
    coverCenter = NeutralCoverCenter,
    cardColors = PixelCardColors,
    accentColors = PixelAccentColors
)

private val DarkPixelPalette = PixelColorPalette(
    isDark = true,
    isPureDark = false,
    skyBg = DarkSkyBg,
    skyBgGlow = DarkSkyGlow,
    surfaceCard = DarkSurfaceCard,
    creamSurface = DarkCreamSurface,
    surfaceTint = DarkSurfaceTint,
    ink = DarkTextPrimary,
    border = DarkBorder,
    shadow = DarkShadow,
    mutedText = DarkMutedText,
    onAccent = Color(0xFF0A1019),
    cyan = DarkCyan,
    cyanLight = DarkCyanLight,
    coral = DarkCoral,
    coralLight = DarkCoralLight,
    yellow = DarkYellow,
    yellowLight = DarkYellowLight,
    mint = DarkMint,
    mintLight = DarkMintLight,
    folderSurface = DarkNeutralFolderSurface,
    coverBg = DarkNeutralCoverBg,
    coverRing = DarkNeutralCoverRing,
    coverCenter = DarkNeutralCoverCenter,
    cardColors = DarkCardColors,
    accentColors = DarkAccentColors
)

private val PureDarkPixelPalette = PixelColorPalette(
    isDark = true,
    isPureDark = true,
    skyBg = PureBlack,
    skyBgGlow = PureBlack,
    surfaceCard = PureBlack,
    creamSurface = PureBlack,
    surfaceTint = PureBlack,
    ink = PureWhite,
    border = PureWhite,
    shadow = PureWhite,
    mutedText = PureWhite,
    onAccent = PureBlack,
    cyan = PureWhite,
    cyanLight = PureWhite,
    coral = PureWhite,
    coralLight = PureWhite,
    yellow = PureWhite,
    yellowLight = PureWhite,
    mint = PureWhite,
    mintLight = PureWhite,
    folderSurface = PureBlack,
    coverBg = PureBlack,
    coverRing = PureWhite,
    coverCenter = PureWhite,
    cardColors = PureDarkCardColors,
    accentColors = PureDarkAccentColors
)

val LocalPixelColors = staticCompositionLocalOf { LightPixelPalette }

object PixelTheme {
    val colors: PixelColorPalette
        @Composable
        get() = LocalPixelColors.current
}

private val PixelLightColorScheme = lightColorScheme(
    primary = PixelCyan,
    onPrimary = PixelSurfaceCard,
    primaryContainer = PixelCyanLight,
    onPrimaryContainer = PixelInk,
    secondary = PixelCoral,
    onSecondary = PixelSurfaceCard,
    secondaryContainer = PixelCoralLight,
    onSecondaryContainer = PixelInk,
    tertiary = PixelYellow,
    onTertiary = PixelInk,
    tertiaryContainer = PixelYellowLight,
    onTertiaryContainer = PixelInk,
    background = PixelSkyBg,
    onBackground = PixelInk,
    surface = PixelSurfaceCard,
    onSurface = PixelInk,
    surfaceVariant = PixelSurfaceTint,
    onSurfaceVariant = PixelMutedText,
    outline = PixelInk,
    outlineVariant = Color(0xFFBBD3DC)
)

private val PixelDarkColorScheme = darkColorScheme(
    primary = DarkCyan,
    onPrimary = Color(0xFF07131B),
    primaryContainer = DarkCyanLight,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkCoral,
    onSecondary = Color(0xFF1F080D),
    secondaryContainer = DarkCoralLight,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkYellow,
    onTertiary = PixelInk,
    tertiaryContainer = DarkYellowLight,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkSkyBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurfaceCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceTint,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
    outlineVariant = Color(0xFF28364D)
)

private val PixelPureDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = PureWhite,
    onPrimaryContainer = PureBlack,
    secondary = PureWhite,
    onSecondary = PureBlack,
    secondaryContainer = PureWhite,
    onSecondaryContainer = PureBlack,
    tertiary = PureWhite,
    onTertiary = PureBlack,
    tertiaryContainer = PureWhite,
    onTertiaryContainer = PureBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = PureBlack,
    onSurface = PureWhite,
    surfaceVariant = PureBlack,
    onSurfaceVariant = PureWhite,
    outline = PureWhite,
    outlineVariant = PureWhite,
    error = PureWhite,
    onError = PureBlack,
    inverseSurface = PureWhite,
    inverseOnSurface = PureBlack,
    inversePrimary = PureBlack
)

val PixelShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp)
)

@Composable
fun isThemeDark(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK, AppThemeMode.PURE_DARK -> true
}

@Composable
fun PixelBeatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureDark: Boolean = false,
    customBlackArgb: Int? = null,
    customWhiteArgb: Int? = null,
    content: @Composable () -> Unit
) {
    val blackOverride = customBlackArgb?.let { Color(it) }
    val whiteOverride = customWhiteArgb?.let { Color(it) }
    val effectivePureBlack = blackOverride ?: PureBlack
    val effectivePureWhite = whiteOverride ?: PureWhite

    val pixelColors = when {
        pureDark -> {
            val base = PureDarkPixelPalette
            base.copy(
                skyBg = effectivePureBlack,
                skyBgGlow = effectivePureBlack,
                surfaceCard = effectivePureBlack,
                creamSurface = effectivePureBlack,
                surfaceTint = effectivePureBlack,
                ink = effectivePureWhite,
                border = effectivePureWhite,
                shadow = effectivePureWhite,
                mutedText = effectivePureWhite,
                onAccent = effectivePureBlack,
                cyan = effectivePureWhite,
                cyanLight = effectivePureWhite,
                coral = effectivePureWhite,
                coralLight = effectivePureWhite,
                yellow = effectivePureWhite,
                yellowLight = effectivePureWhite,
                mint = effectivePureWhite,
                mintLight = effectivePureWhite,
                folderSurface = effectivePureBlack,
                coverBg = effectivePureBlack,
                coverRing = effectivePureWhite,
                coverCenter = effectivePureWhite,
                pureBlack = effectivePureBlack,
                pureWhite = effectivePureWhite,
                cardColors = List(5) { effectivePureBlack },
                accentColors = List(5) { effectivePureBlack }
            )
        }

        darkTheme -> {
            val base = DarkPixelPalette
            val newSky = blackOverride ?: base.skyBg
            val newInk = whiteOverride ?: base.ink
            val newSurfaceCard = if (blackOverride != null) lerp(blackOverride, newInk, 0.08f) else base.surfaceCard
            val newCreamSurface = if (blackOverride != null) lerp(blackOverride, newInk, 0.11f) else base.creamSurface
            val newSurfaceTint = if (blackOverride != null) lerp(blackOverride, newInk, 0.14f) else base.surfaceTint
            val newFolder = if (blackOverride != null) lerp(blackOverride, newInk, 0.14f) else base.folderSurface
            base.copy(
                skyBg = newSky,
                skyBgGlow = if (blackOverride != null) lerp(blackOverride, newInk, 0.06f) else base.skyBgGlow,
                surfaceCard = newSurfaceCard,
                creamSurface = newCreamSurface,
                surfaceTint = newSurfaceTint,
                ink = newInk,
                mutedText = if (whiteOverride != null) whiteOverride.copy(alpha = 0.72f) else base.mutedText,
                shadow = if (blackOverride != null) lerp(blackOverride, PureBlack, 0.35f) else base.shadow,
                onAccent = blackOverride ?: base.onAccent,
                folderSurface = newFolder,
                coverBg = if (blackOverride != null) lerp(blackOverride, newInk, 0.10f) else base.coverBg,
                coverCenter = whiteOverride ?: base.coverCenter,
                pureBlack = effectivePureBlack,
                pureWhite = effectivePureWhite,
                cardColors = if (blackOverride != null) {
                    listOf(
                        newSurfaceCard,
                        lerp(blackOverride, newInk, 0.10f),
                        lerp(blackOverride, newInk, 0.12f),
                        lerp(blackOverride, newInk, 0.09f),
                        lerp(blackOverride, newInk, 0.14f)
                    )
                } else {
                    base.cardColors
                },
                accentColors = if (blackOverride != null) {
                    listOf(
                        newSurfaceCard,
                        lerp(blackOverride, newInk, 0.12f),
                        lerp(blackOverride, newInk, 0.16f),
                        lerp(blackOverride, newInk, 0.20f),
                        lerp(blackOverride, newInk, 0.24f)
                    )
                } else {
                    base.accentColors
                }
            )
        }

        else -> {
            val base = LightPixelPalette
            val newInk = blackOverride ?: base.ink
            val newWhite = whiteOverride ?: base.surfaceCard
            base.copy(
                surfaceCard = newWhite,
                creamSurface = if (whiteOverride != null) lerp(whiteOverride, PixelCreamSurface, 0.25f) else base.creamSurface,
                ink = newInk,
                border = newInk,
                shadow = newInk,
                mutedText = if (blackOverride != null) blackOverride.copy(alpha = 0.70f) else base.mutedText,
                onAccent = whiteOverride ?: base.onAccent,
                pureBlack = effectivePureBlack,
                pureWhite = effectivePureWhite,
                cardColors = if (whiteOverride != null) {
                    base.cardColors.mapIndexed { idx, c -> if (idx == 0) whiteOverride else lerp(c, whiteOverride, 0.55f) }
                } else {
                    base.cardColors
                },
                accentColors = if (whiteOverride != null) {
                    base.accentColors.mapIndexed { idx, c -> if (idx == 0) whiteOverride else lerp(c, whiteOverride, 0.45f) }
                } else {
                    base.accentColors
                }
            )
        }
    }

    val materialScheme = when {
        pureDark -> PixelPureDarkColorScheme.copy(
            primary = effectivePureWhite,
            onPrimary = effectivePureBlack,
            primaryContainer = effectivePureWhite,
            onPrimaryContainer = effectivePureBlack,
            secondary = effectivePureWhite,
            onSecondary = effectivePureBlack,
            secondaryContainer = effectivePureWhite,
            onSecondaryContainer = effectivePureBlack,
            tertiary = effectivePureWhite,
            onTertiary = effectivePureBlack,
            tertiaryContainer = effectivePureWhite,
            onTertiaryContainer = effectivePureBlack,
            background = effectivePureBlack,
            onBackground = effectivePureWhite,
            surface = effectivePureBlack,
            onSurface = effectivePureWhite,
            surfaceVariant = effectivePureBlack,
            onSurfaceVariant = effectivePureWhite,
            outline = effectivePureWhite,
            outlineVariant = effectivePureWhite,
            error = effectivePureWhite,
            onError = effectivePureBlack,
            inverseSurface = effectivePureWhite,
            inverseOnSurface = effectivePureBlack,
            inversePrimary = effectivePureBlack
        )

        darkTheme -> PixelDarkColorScheme.copy(
            background = pixelColors.skyBg,
            onBackground = pixelColors.ink,
            surface = pixelColors.surfaceCard,
            onSurface = pixelColors.ink,
            surfaceVariant = pixelColors.surfaceTint,
            onSurfaceVariant = pixelColors.mutedText
        )

        else -> PixelLightColorScheme.copy(
            onPrimary = pixelColors.surfaceCard,
            onPrimaryContainer = pixelColors.ink,
            onSecondary = pixelColors.surfaceCard,
            onSecondaryContainer = pixelColors.ink,
            onTertiary = pixelColors.ink,
            onTertiaryContainer = pixelColors.ink,
            onBackground = pixelColors.ink,
            surface = pixelColors.surfaceCard,
            onSurface = pixelColors.ink,
            outline = pixelColors.ink
        )
    }

    CompositionLocalProvider(LocalPixelColors provides pixelColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = AppTypography,
            shapes = PixelShapes,
            content = content
        )
    }
}
