package com.nadinee.christmasapi.ui.theme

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

@Immutable
data class ExplorerSemanticColors(
    val isDark: Boolean,
    val codeBackground: Color,
    val codeGutter: Color,
    val jsonKey: Color,
    val jsonString: Color,
    val jsonNumber: Color,
    val jsonBoolean: Color,
    val jsonNull: Color,
    val jsonPunctuation: Color,
    val searchHighlightBg: Color,
    val searchHighlightFg: Color,
    val getColor: Color,
    val getBg: Color,
    val postColor: Color,
    val postBg: Color,
    val putColor: Color,
    val putBg: Color,
    val patchColor: Color,
    val patchBg: Color,
    val deleteColor: Color,
    val deleteBg: Color,
    val successColor: Color,
    val successBg: Color,
    val warningColor: Color,
    val warningBg: Color,
    val errorColor: Color,
    val errorBg: Color,
    val goldAccent: Color,
    val borderSubtle: Color
)

private val DarkExplorerColors = ExplorerSemanticColors(
    isDark = true,
    codeBackground = SpruceVoid,
    codeGutter = SnowTextDim,
    jsonKey = FrostMint,
    jsonString = CandleGold,
    jsonNumber = GlacierBlue,
    jsonBoolean = AuroraLavender,
    jsonNull = Cranberry,
    jsonPunctuation = SnowTextMuted,
    searchHighlightBg = Color(0xFF5D4615),
    searchHighlightFg = SnowText,
    getColor = FrostMint,
    getBg = FrostMintDeep,
    postColor = CandleGold,
    postBg = CandleGoldDeep,
    putColor = GlacierBlue,
    putBg = GlacierBlueDeep,
    patchColor = AuroraLavender,
    patchBg = AuroraLavenderDeep,
    deleteColor = Cranberry,
    deleteBg = CranberryDeep,
    successColor = FrostMint,
    successBg = FrostMintDeep,
    warningColor = CandleGold,
    warningBg = CandleGoldDeep,
    errorColor = Cranberry,
    errorBg = CranberryDeep,
    goldAccent = CandleGold,
    borderSubtle = SpruceOutlineSubtle
)

private val LightExplorerColors = ExplorerSemanticColors(
    isDark = false,
    codeBackground = Color(0xFFF9F8F4),
    codeGutter = InkTextDim,
    jsonKey = PinePrimary,
    jsonString = Color(0xFF8C5A08),
    jsonNumber = SlateBlue,
    jsonBoolean = PlumAccent,
    jsonNull = BerryError,
    jsonPunctuation = InkTextMuted,
    searchHighlightBg = Color(0xFFFBE19B),
    searchHighlightFg = InkText,
    getColor = PinePrimary,
    getBg = PinePrimaryContainer,
    postColor = AmberTertiary,
    postBg = AmberTertiaryContainer,
    putColor = SlateBlue,
    putBg = SlateBlueContainer,
    patchColor = PlumAccent,
    patchBg = PlumAccentContainer,
    deleteColor = BerryError,
    deleteBg = BerryErrorContainer,
    successColor = PinePrimary,
    successBg = PinePrimaryContainer,
    warningColor = AmberTertiary,
    warningBg = AmberTertiaryContainer,
    errorColor = BerryError,
    errorBg = BerryErrorContainer,
    goldAccent = AmberTertiary,
    borderSubtle = ParchmentOutlineSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = FrostMint,
    onPrimary = SpruceVoid,
    primaryContainer = FrostMintDeep,
    onPrimaryContainer = FrostMint,
    secondary = CandleGold,
    onSecondary = SpruceVoid,
    secondaryContainer = CandleGoldDeep,
    onSecondaryContainer = CandleGold,
    tertiary = GlacierBlue,
    onTertiary = SpruceVoid,
    tertiaryContainer = GlacierBlueDeep,
    onTertiaryContainer = GlacierBlue,
    error = Cranberry,
    onError = SpruceVoid,
    errorContainer = CranberryDeep,
    onErrorContainer = Cranberry,
    background = SpruceCanvas,
    onBackground = SnowText,
    surface = SpruceSurface,
    onSurface = SnowText,
    surfaceVariant = SpruceSurfaceHigh,
    onSurfaceVariant = SnowTextMuted,
    surfaceContainerLowest = SpruceVoid,
    surfaceContainerLow = SpruceSurface,
    surfaceContainer = SpruceSurfaceHigh,
    surfaceContainerHigh = SpruceSurfaceHighest,
    outline = SpruceOutline,
    outlineVariant = SpruceOutlineSubtle
)

private val LightColorScheme = lightColorScheme(
    primary = PinePrimary,
    onPrimary = Color.White,
    primaryContainer = PinePrimaryContainer,
    onPrimaryContainer = PinePrimary,
    secondary = AmberTertiary,
    onSecondary = Color.White,
    secondaryContainer = AmberTertiaryContainer,
    onSecondaryContainer = AmberTertiary,
    tertiary = SlateBlue,
    onTertiary = Color.White,
    tertiaryContainer = SlateBlueContainer,
    onTertiaryContainer = SlateBlue,
    error = BerryError,
    onError = Color.White,
    errorContainer = BerryErrorContainer,
    onErrorContainer = BerryError,
    background = ParchmentCanvas,
    onBackground = InkText,
    surface = ParchmentSurface,
    onSurface = InkText,
    surfaceVariant = ParchmentSurfaceHigh,
    onSurfaceVariant = InkTextMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentSurfaceHigh,
    surfaceContainerHigh = ParchmentSurfaceHighest,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineSubtle
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

val LocalExplorerColors = staticCompositionLocalOf { DarkExplorerColors }

object ExplorerTheme {
    val colors: ExplorerSemanticColors
        @Composable get() = LocalExplorerColors.current
}

@Composable
fun ChristmasApiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkExplorerColors else LightExplorerColors

    CompositionLocalProvider(LocalExplorerColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
