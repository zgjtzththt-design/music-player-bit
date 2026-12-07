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
    content: @Composable () -> Unit
) {
    val pixelColors = when {
        pureDark -> PureDarkPixelPalette
        darkTheme -> DarkPixelPalette
        else -> LightPixelPalette
    }
    val materialScheme = when {
        pureDark -> PixelPureDarkColorScheme
        darkTheme -> PixelDarkColorScheme
        else -> PixelLightColorScheme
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
