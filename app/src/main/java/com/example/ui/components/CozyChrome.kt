package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppTab
import com.example.data.AppThemePreset
import com.example.ui.theme.LocalPetalPalette
import com.example.ui.theme.SearchEspresso

fun themeBackgroundRes(preset: AppThemePreset): Int = when (preset) {
    AppThemePreset.FLORAL_RUG -> R.drawable.img_floral_bg_1798224956171
    AppThemePreset.MINT_TEA -> R.drawable.img_bg_mint_tea_1798334929354
    AppThemePreset.LAVENDER_DUSK -> R.drawable.img_bg_lavender_1798334930116
    AppThemePreset.SUNSET_PEACH -> R.drawable.img_bg_sunset_peach_1798334930492
    AppThemePreset.COCOA_NIGHT -> R.drawable.img_bg_cocoa_night_1798334930852
}

@Composable
fun FloralWallpaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalPetalPalette.current
    val bgRes = themeBackgroundRes(palette.preset)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(bgRes)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize().background(palette.canvas)) {
        AsyncImage(
            model = bgRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.wallpaperTint.copy(alpha = (palette.wallpaperVeilAlpha * 0.78f).coerceAtMost(0.95f)),
                            palette.wallpaperTint.copy(alpha = palette.wallpaperVeilAlpha),
                            palette.wallpaperTint.copy(alpha = (palette.wallpaperVeilAlpha * 0.88f).coerceAtMost(0.95f))
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun FrostedFolderCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    cornerRadius: Dp = 28.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalPetalPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor ?: palette.frostedFolder,
        border = BorderStroke(1.dp, borderColor ?: palette.iconBorder.copy(alpha = 0.22f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun PastelIconTile(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    tintBackground: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    testTag: String? = null
) {
    val palette = LocalPetalPalette.current
    val appliedModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Column(
        modifier = appliedModifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = accentColor),
                onClick = onClick
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.pill)
                    .border(1.4.dp, palette.iconBorder.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tintBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            if (badgeText != null) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    border = BorderStroke(1.5.dp, palette.pill)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (palette.isDark) palette.canvas else Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EspressoSearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onMicClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    val bg = if (palette.isDark) palette.pill else SearchEspresso.copy(alpha = 0.90f)
    val textColor = if (palette.isDark) palette.ink else Color(0xFFF7F3E6)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("espresso_search_bar"),
        shape = RoundedCornerShape(26.dp),
        color = bg,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = textColor.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = textColor,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(palette.primaryMain),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = textColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else if (onMicClick != null) {
                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier.testTag("search_bar_mic_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Quick voice dictation",
                        tint = textColor.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CozyBottomNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(30.dp),
        color = palette.frostedNav,
        border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.25f)),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val (selectedIcon, unselectedIcon, accent, pillBg) = tabVisuals(tab, palette)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (selected) pillBg else Color.Transparent)
                        .clickable { onSelectTab(tab) }
                        .testTag("nav_${tab.name.lowercase()}")
                        .semantics { contentDescription = tab.label },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (selected) selectedIcon else unselectedIcon,
                            contentDescription = null,
                            tint = if (selected) accent else palette.ink.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) accent else palette.ink.copy(alpha = 0.65f),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CozyNavRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    NavigationRail(
        modifier = modifier.padding(vertical = 8.dp),
        containerColor = palette.frostedNav
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        AppTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (selectedIcon, unselectedIcon, accent, pillBg) = tabVisuals(tab, palette)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) selectedIcon else unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = accent,
                    selectedTextColor = accent,
                    indicatorColor = pillBg,
                    unselectedIconColor = palette.ink.copy(alpha = 0.6f),
                    unselectedTextColor = palette.ink.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
            )
        }
    }
}

data class TabVisual(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accent: Color,
    val pillBg: Color
)

private fun tabVisuals(tab: AppTab, palette: com.example.ui.theme.PetalPalette): TabVisual = when (tab) {
    AppTab.HOME -> TabVisual(Icons.Filled.GridView, Icons.Outlined.GridView, palette.ink, palette.pill)
    AppTab.VOICE -> TabVisual(Icons.Filled.Mic, Icons.Outlined.Mic, palette.primaryAccent, palette.primarySoft)
    AppTab.WATER -> TabVisual(Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop, palette.tertiaryAccent, palette.tertiarySoft)
    AppTab.REMINDERS -> TabVisual(Icons.Filled.Notifications, Icons.Outlined.Notifications, palette.warmAccent, palette.warmSoft)
}

@Composable
fun slotTintPair(tintKey: String): Pair<Color, Color> {
    val palette = LocalPetalPalette.current
    return when (tintKey) {
        "green" -> palette.secondaryMain to palette.secondarySoft
        "blue" -> palette.tertiaryMain to palette.tertiarySoft
        "marigold" -> palette.warmMain to palette.warmSoft
        else -> palette.primaryMain to palette.primarySoft
    }
}

@Composable
fun slotIconColor(tintKey: String): Color {
    val palette = LocalPetalPalette.current
    return when (tintKey) {
        "green" -> palette.secondaryAccent
        "blue" -> palette.tertiaryAccent
        "marigold" -> palette.warmAccent
        else -> palette.primaryAccent
    }
}
