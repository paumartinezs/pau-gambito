package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GambitoDarkColorScheme = darkColorScheme(
    primary = TournamentGold,
    onPrimary = ObsidianBg,
    primaryContainer = Color(0xFF3E3114),
    onPrimaryContainer = Color(0xFFFFE09B),
    secondary = EmeraldAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = Color(0xFFB7F0CE),
    tertiary = ClassGreat,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = MutedSageText,
    surfaceContainerHigh = ObsidianElevated,
    outline = OutlineDark,
    error = ClassBlunder,
    onError = Color.White
)

private val GambitoLightColorScheme = lightColorScheme(
    primary = TournamentGoldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7E4B6),
    onPrimaryContainer = Color(0xFF2E2003),
    secondary = Color(0xFF267B4C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD0F2DD),
    onSecondaryContainer = Color(0xFF0A2E1A),
    tertiary = Color(0xFF2764C5),
    onTertiary = Color.White,
    background = WarmParchmentBg,
    onBackground = CharcoalInk,
    surface = WarmPaperSurface,
    onSurface = CharcoalInk,
    surfaceVariant = WarmCardVariant,
    onSurfaceVariant = WalnutMutedInk,
    surfaceContainerHigh = Color(0xFFE4DDD0),
    outline = OutlineLight,
    error = Color(0xFFC63645),
    onError = Color.White
)

val GambitoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GambitoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GambitoDarkColorScheme else GambitoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GambitoTypography,
        shapes = GambitoShapes,
        content = content
    )
}
