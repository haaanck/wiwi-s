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
import com.example.ui.theme.BlushPill
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FrostedFolder
import com.example.ui.theme.FrostedNav
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.MossGreen
import com.example.ui.theme.MossGreenSoft
import com.example.ui.theme.PetalPink
import com.example.ui.theme.PetalPinkSoft
import com.example.ui.theme.SearchEspresso
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SkyMistSoft
import com.example.ui.theme.WarmIconBorder

@Composable
fun FloralWallpaperBackground(
    modifier: Modifier = Modifier,
    softVeilAlpha: Float = 0.56f,
    content: @Composable () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_floral_bg_1798224956171)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AsyncImage(
            model = R.drawable.img_floral_bg_1798224956171,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Soft creamy veil keeps the tufted floral rug unmistakable while ensuring high text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CreamCanvas.copy(alpha = softVeilAlpha * 0.72f),
                            CreamCanvas.copy(alpha = softVeilAlpha),
                            CreamCanvas.copy(alpha = softVeilAlpha * 0.85f)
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
    containerColor: Color = FrostedFolder,
    borderColor: Color = WarmIconBorder.copy(alpha = 0.16f),
    cornerRadius: Dp = 28.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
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
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(BlushPill)
                    .border(1.4.dp, WarmIconBorder.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tintBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            if (badgeText != null) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    border = BorderStroke(1.5.dp, BlushPill),
                    modifier = Modifier.padding(top = 0.dp, end = 0.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = EspressoInk,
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
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("espresso_search_bar"),
        shape = RoundedCornerShape(26.dp),
        color = SearchEspresso.copy(alpha = 0.90f),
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
                tint = CreamCanvas.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CreamCanvas.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = CreamCanvas,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(PetalPink),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = CreamCanvas.copy(alpha = 0.85f),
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
                        tint = CreamCanvas.copy(alpha = 0.9f),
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
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(30.dp),
        color = FrostedNav,
        border = BorderStroke(1.dp, WarmIconBorder.copy(alpha = 0.22f)),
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
                val (selectedIcon, unselectedIcon, accent, pillBg) = tabVisuals(tab)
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
                            tint = if (selected) accent else EspressoInk.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) accent else EspressoInk.copy(alpha = 0.65f),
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
    NavigationRail(
        modifier = modifier.padding(vertical = 8.dp),
        containerColor = FrostedNav
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        AppTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (selectedIcon, unselectedIcon, accent, pillBg) = tabVisuals(tab)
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
                    unselectedIconColor = EspressoInk.copy(alpha = 0.6f),
                    unselectedTextColor = EspressoInk.copy(alpha = 0.6f)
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

private fun tabVisuals(tab: AppTab): TabVisual = when (tab) {
    AppTab.HOME -> TabVisual(Icons.Filled.GridView, Icons.Outlined.GridView, EspressoInk, BlushPill)
    AppTab.VOICE -> TabVisual(Icons.Filled.Mic, Icons.Outlined.Mic, Color(0xFFA94D6A), PetalPinkSoft)
    AppTab.WATER -> TabVisual(Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop, Color(0xFF35647D), SkyMistSoft)
    AppTab.REMINDERS -> TabVisual(Icons.Filled.Notifications, Icons.Outlined.Notifications, Color(0xFF8E5516), MarigoldSoft)
}

fun slotTintPair(tintKey: String): Pair<Color, Color> = when (tintKey) {
    "green" -> MossGreen to MossGreenSoft
    "blue" -> SkyMist to SkyMistSoft
    "marigold" -> Marigold to MarigoldSoft
    else -> PetalPink to PetalPinkSoft
}

fun slotIconColor(tintKey: String): Color = when (tintKey) {
    "green" -> Color(0xFF4E6B22)
    "blue" -> Color(0xFF35647D)
    "marigold" -> Color(0xFF8E5516)
    else -> Color(0xFFA94D6A)
}
