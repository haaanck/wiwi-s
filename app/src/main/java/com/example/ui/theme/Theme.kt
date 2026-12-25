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

private val PetalKitLightColors = lightColorScheme(
    primary = PetalPinkDeep,
    onPrimary = Color.White,
    primaryContainer = PetalPinkSoft,
    onPrimaryContainer = EspressoInk,
    secondary = MossGreenDeep,
    onSecondary = Color.White,
    secondaryContainer = MossGreenSoft,
    onSecondaryContainer = EspressoInk,
    tertiary = SkyMistDeep,
    onTertiary = Color.White,
    tertiaryContainer = SkyMistSoft,
    onTertiaryContainer = EspressoInk,
    background = CreamCanvas,
    onBackground = EspressoInk,
    surface = LinenCard,
    onSurface = EspressoInk,
    surfaceVariant = BlushPill,
    onSurfaceVariant = CocoaMuted,
    outline = SoftOutline,
    outlineVariant = Color(0xFFE1D6C9),
    surfaceContainerLowest = Color(0xFFFFFCF6),
    surfaceContainerLow = LinenCard,
    surfaceContainer = FrostedFolder,
    surfaceContainerHigh = BlushPill,
    surfaceContainerHighest = Color(0xFFE9DDD5)
)

private val PetalKitDarkColors = darkColorScheme(
    primary = PetalPinkDark,
    onPrimary = EspressoNight,
    primaryContainer = Color(0xFF5A3340),
    onPrimaryContainer = CreamInkLight,
    secondary = MossGreenDark,
    onSecondary = EspressoNight,
    secondaryContainer = Color(0xFF394624),
    onSecondaryContainer = CreamInkLight,
    tertiary = SkyMistDark,
    onTertiary = EspressoNight,
    tertiaryContainer = Color(0xFF284250),
    onTertiaryContainer = CreamInkLight,
    background = EspressoNight,
    onBackground = CreamInkLight,
    surface = EspressoNightSurface,
    onSurface = CreamInkLight,
    surfaceVariant = EspressoNightCard,
    onSurfaceVariant = OatmealMuted,
    outline = Color(0xFF6B5D51),
    outlineVariant = Color(0xFF473D35)
)

val PetalKitShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PetalKitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PetalKitDarkColors else PetalKitLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PetalKitShapes,
        content = content
    )
}
