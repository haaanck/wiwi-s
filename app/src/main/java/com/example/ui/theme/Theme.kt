package com.example.ui.theme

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
import com.example.data.AppThemePreset

@Immutable
data class PetalPalette(
    val preset: AppThemePreset,
    val isDark: Boolean,
    val canvas: Color,
    val card: Color,
    val frostedFolder: Color,
    val frostedNav: Color,
    val pill: Color,
    val ink: Color,
    val inkMuted: Color,
    val iconBorder: Color,
    val primaryAccent: Color,
    val primarySoft: Color,
    val primaryMain: Color,
    val secondaryAccent: Color,
    val secondarySoft: Color,
    val secondaryMain: Color,
    val tertiaryAccent: Color,
    val tertiarySoft: Color,
    val tertiaryMain: Color,
    val warmAccent: Color,
    val warmSoft: Color,
    val warmMain: Color,
    val wallpaperVeilAlpha: Float,
    val wallpaperTint: Color
)

private val FloralRugPalette = PetalPalette(
    preset = AppThemePreset.FLORAL_RUG,
    isDark = false,
    canvas = CreamCanvas,
    card = LinenCard,
    frostedFolder = FrostedFolder,
    frostedNav = FrostedNav,
    pill = BlushPill,
    ink = EspressoInk,
    inkMuted = CocoaMuted,
    iconBorder = WarmIconBorder,
    primaryAccent = PetalPinkDeep,
    primarySoft = PetalPinkSoft,
    primaryMain = PetalPink,
    secondaryAccent = MossGreenDeep,
    secondarySoft = MossGreenSoft,
    secondaryMain = MossGreen,
    tertiaryAccent = SkyMistDeep,
    tertiarySoft = SkyMistSoft,
    tertiaryMain = SkyMist,
    warmAccent = MarigoldDeep,
    warmSoft = MarigoldSoft,
    warmMain = Marigold,
    wallpaperVeilAlpha = 0.56f,
    wallpaperTint = CreamCanvas
)

private val MintTeaPalette = PetalPalette(
    preset = AppThemePreset.MINT_TEA,
    isDark = false,
    canvas = Color(0xFFEEF5EE),
    card = Color(0xFFF6FBF6),
    frostedFolder = Color(0xDCE3EFE4),
    frostedNav = Color(0xECF5FAF5),
    pill = Color(0xFFE1EEE3),
    ink = Color(0xFF283B30),
    inkMuted = Color(0xFF536B5C),
    iconBorder = Color(0xFF5E7A67),
    primaryAccent = Color(0xFF2F6F4E),
    primarySoft = Color(0xFFDDF0E5),
    primaryMain = Color(0xFF7CB894),
    secondaryAccent = Color(0xFF8C6324),
    secondarySoft = Color(0xFFF9EED8),
    secondaryMain = Color(0xFFE5BE72),
    tertiaryAccent = Color(0xFF2E6A78),
    tertiarySoft = Color(0xFFDCF0F3),
    tertiaryMain = Color(0xFF82BEC9),
    warmAccent = Color(0xFFA9556C),
    warmSoft = Color(0xFFF8E5EB),
    warmMain = Color(0xFFEC9EB3),
    wallpaperVeilAlpha = 0.72f,
    wallpaperTint = Color(0xFFEBF4EC)
)

private val LavenderDuskPalette = PetalPalette(
    preset = AppThemePreset.LAVENDER_DUSK,
    isDark = false,
    canvas = Color(0xFFF4EFF9),
    card = Color(0xFFFAF7FD),
    frostedFolder = Color(0xDCECE3F4),
    frostedNav = Color(0xECF9F5FC),
    pill = Color(0xFFECE2F5),
    ink = Color(0xFF392E47),
    inkMuted = Color(0xFF675A77),
    iconBorder = Color(0xFF78668D),
    primaryAccent = Color(0xFF6C4B94),
    primarySoft = Color(0xFFEBE1F7),
    primaryMain = Color(0xFFBBA0DE),
    secondaryAccent = Color(0xFF476F64),
    secondarySoft = Color(0xFFDFF0EA),
    secondaryMain = Color(0xFF8BC0AF),
    tertiaryAccent = Color(0xFF3D638A),
    tertiarySoft = Color(0xFFE0ECF7),
    tertiaryMain = Color(0xFF93B8DB),
    warmAccent = Color(0xFF9C5E73),
    warmSoft = Color(0xFFF8E4EC),
    warmMain = Color(0xFFE9A6BD),
    wallpaperVeilAlpha = 0.76f,
    wallpaperTint = Color(0xFFF3ECFA)
)

private val SunsetPeachPalette = PetalPalette(
    preset = AppThemePreset.SUNSET_PEACH,
    isDark = false,
    canvas = Color(0xFFFCF1E8),
    card = Color(0xFFFFF8F2),
    frostedFolder = Color(0xDCF7E5D6),
    frostedNav = Color(0xECFFF7F0),
    pill = Color(0xFFF7E4D5),
    ink = Color(0xFF4A3128),
    inkMuted = Color(0xFF7B5C50),
    iconBorder = Color(0xFF926E5E),
    primaryAccent = Color(0xFFB4523B),
    primarySoft = Color(0xFFFCE2DA),
    primaryMain = Color(0xFFED9C86),
    secondaryAccent = Color(0xFF566E36),
    secondarySoft = Color(0xFFE8F0DA),
    secondaryMain = Color(0xFFA0BA72),
    tertiaryAccent = Color(0xFF326D7A),
    tertiarySoft = Color(0xFFDEF0F2),
    tertiaryMain = Color(0xFF88BFC7),
    warmAccent = Color(0xFFA6681B),
    warmSoft = Color(0xFFFEEFD8),
    warmMain = Color(0xFFF3B86A),
    wallpaperVeilAlpha = 0.74f,
    wallpaperTint = Color(0xFFFCEFE4)
)

private val CocoaNightPalette = PetalPalette(
    preset = AppThemePreset.COCOA_NIGHT,
    isDark = true,
    canvas = Color(0xFF211C18),
    card = Color(0xFF2E2722),
    frostedFolder = Color(0xE0312A24),
    frostedNav = Color(0xF02B241F),
    pill = Color(0xFF3D342C),
    ink = Color(0xFFF6EFE2),
    inkMuted = Color(0xFFC9BEB0),
    iconBorder = Color(0xFF7A6A5D),
    primaryAccent = Color(0xFFF3A7BD),
    primarySoft = Color(0xFF4F303B),
    primaryMain = Color(0xFFEEA6B9),
    secondaryAccent = Color(0xFFB5D27B),
    secondarySoft = Color(0xFF354225),
    secondaryMain = Color(0xFF93B652),
    tertiaryAccent = Color(0xFFA5CFE5),
    tertiarySoft = Color(0xFF263E4B),
    tertiaryMain = Color(0xFF9AC3D9),
    warmAccent = Color(0xFFF5BC71),
    warmSoft = Color(0xFF4D3922),
    warmMain = Color(0xFFF1AE5D),
    wallpaperVeilAlpha = 0.88f,
    wallpaperTint = Color(0xFF201A16)
)

fun paletteForTheme(preset: AppThemePreset): PetalPalette = when (preset) {
    AppThemePreset.FLORAL_RUG -> FloralRugPalette
    AppThemePreset.MINT_TEA -> MintTeaPalette
    AppThemePreset.LAVENDER_DUSK -> LavenderDuskPalette
    AppThemePreset.SUNSET_PEACH -> SunsetPeachPalette
    AppThemePreset.COCOA_NIGHT -> CocoaNightPalette
}

val LocalPetalPalette = staticCompositionLocalOf { FloralRugPalette }

val PetalKitShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PetalKitTheme(
    themePreset: AppThemePreset = AppThemePreset.FLORAL_RUG,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(themePreset)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primaryAccent,
            onPrimary = palette.canvas,
            primaryContainer = palette.primarySoft,
            onPrimaryContainer = palette.ink,
            secondary = palette.secondaryAccent,
            onSecondary = palette.canvas,
            secondaryContainer = palette.secondarySoft,
            onSecondaryContainer = palette.ink,
            tertiary = palette.tertiaryAccent,
            onTertiary = palette.canvas,
            tertiaryContainer = palette.tertiarySoft,
            onTertiaryContainer = palette.ink,
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.card,
            onSurface = palette.ink,
            surfaceVariant = palette.pill,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.iconBorder,
            outlineVariant = palette.iconBorder.copy(alpha = 0.4f)
        )
    } else {
        lightColorScheme(
            primary = palette.primaryAccent,
            onPrimary = Color.White,
            primaryContainer = palette.primarySoft,
            onPrimaryContainer = palette.ink,
            secondary = palette.secondaryAccent,
            onSecondary = Color.White,
            secondaryContainer = palette.secondarySoft,
            onSecondaryContainer = palette.ink,
            tertiary = palette.tertiaryAccent,
            onTertiary = Color.White,
            tertiaryContainer = palette.tertiarySoft,
            onTertiaryContainer = palette.ink,
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.card,
            onSurface = palette.ink,
            surfaceVariant = palette.pill,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.iconBorder.copy(alpha = 0.6f),
            outlineVariant = palette.iconBorder.copy(alpha = 0.25f)
        )
    }

    CompositionLocalProvider(LocalPetalPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = PetalKitShapes,
            content = content
        )
    }
}
