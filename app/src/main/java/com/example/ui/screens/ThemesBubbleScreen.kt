package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppThemePreset
import com.example.data.BubbleCustomization
import com.example.data.BubbleIconStyle
import com.example.data.BubblePalette
import com.example.data.BubbleTool
import com.example.ui.components.FrostedFolderCard
import com.example.ui.components.Glossy3DBubbleSphere
import com.example.ui.components.bubbleStyleIcon
import com.example.ui.components.themeBackgroundRes
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LocalPetalPalette
import com.example.ui.theme.paletteForTheme
import kotlin.math.roundToInt
import kotlin.math.sin

fun bubbleToolIcon(tool: BubbleTool): ImageVector = when (tool) {
    BubbleTool.WATER -> Icons.Filled.WaterDrop
    BubbleTool.VOICE -> Icons.Filled.Mic
    BubbleTool.SLEEP -> Icons.Filled.Bedtime
    BubbleTool.REMINDERS -> Icons.Filled.NotificationsActive
    BubbleTool.TIMER -> Icons.Filled.Timer
    BubbleTool.CHECKLIST -> Icons.Filled.Checklist
    BubbleTool.MOOD -> Icons.Filled.Mood
    BubbleTool.BREATHE -> Icons.Filled.SelfImprovement
    BubbleTool.SPLIT_CALC -> Icons.Filled.Calculate
    BubbleTool.UNITS -> Icons.Filled.Straighten
    BubbleTool.SOUNDS -> Icons.Filled.GraphicEq
    BubbleTool.THEMES -> Icons.Filled.Palette
    BubbleTool.ADD_SLOT -> Icons.Filled.Add
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemesBubbleScreen(
    currentTheme: AppThemePreset,
    bubbleConfig: BubbleCustomization,
    isBubbleEnabled: Boolean,
    isOverlayRunning: Boolean,
    onBack: () -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onUpdateBubble: (BubbleCustomization) -> Unit,
    onToggleBubble: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    val bobTransition = rememberInfiniteTransition(label = "preview_bob")
    val rawPhase by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "preview_phase"
    )
    val phase = if (bubbleConfig.bobAnimation) rawPhase else 0f
    val bobOffset = if (bubbleConfig.bobAnimation) (sin(phase.toDouble()) * 4.0).dp else 0.dp
    val enabledIds = bubbleConfig.enabledTools.map { it.id }.toSet()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("themes_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.ink)
                    }
                    Column {
                        Text("Themes & Bubble", style = MaterialTheme.typography.headlineMedium, color = palette.ink)
                        Text("Custom wallpapers, colors & bubble tools", style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                    }
                }
            }

            // App Themes Picker with unique wallpaper thumbnail previews
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text("App Themes & Backgrounds", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppThemePreset.entries.forEach { preset ->
                            val selected = preset == currentTheme
                            val p = paletteForTheme(preset)
                            val bgRes = themeBackgroundRes(preset)
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(bgRes)
                            } else null

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) p.primarySoft else palette.pill,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) p.primaryAccent else palette.iconBorder.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectTheme(preset) }
                                    .testTag("theme_preset_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Actual theme background thumbnail
                                    AsyncImage(
                                        model = bgRes,
                                        contentDescription = "${preset.displayName} wallpaper preview",
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(
                                                width = 1.5.dp,
                                                color = if (selected) p.primaryAccent else Color.White,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) p.ink else palette.ink,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) p.inkMuted else palette.inkMuted
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf(p.primaryMain, p.secondaryMain, p.tertiaryMain, p.warmMain).forEach { swatch ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .clip(CircleShape)
                                                        .background(swatch)
                                                )
                                            }
                                        }
                                    }
                                    if (selected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "Selected theme",
                                            tint = p.primaryAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tools in Bubble Picker
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tools in Bubble", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                            Text(
                                text = "Choose which shortcuts pop out of your 3D bubble (${enabledIds.size} selected)",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BubbleTool.entries.forEach { tool ->
                            val isOn = enabledIds.contains(tool.id)
                            FilterChip(
                                selected = isOn,
                                onClick = {
                                    val next = if (isOn) {
                                        if (enabledIds.size > 1) enabledIds - tool.id else enabledIds
                                    } else {
                                        enabledIds + tool.id
                                    }
                                    // Keep consistent order matching enum declaration
                                    val ordered = BubbleTool.entries.map { it.id }.filter { it in next }
                                    onUpdateBubble(bubbleConfig.copy(enabledToolIds = ordered))
                                },
                                label = { Text(tool.shortLabel) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = bubbleToolIcon(tool),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.secondarySoft,
                                    selectedLabelColor = palette.secondaryAccent,
                                    selectedLeadingIconColor = palette.secondaryAccent
                                ),
                                modifier = Modifier.testTag("bubble_tool_toggle_${tool.id}")
                            )
                        }
                    }
                }
            }

            // Live 3D Bubble Preview Stage + Customizer
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("3D Floating Bubble", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                            Text(
                                text = if (isOverlayRunning) "Live across all apps" else "Updates both in-app & overlay bubble",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                        Switch(
                            checked = isBubbleEnabled || isOverlayRunning,
                            onCheckedChange = onToggleBubble,
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.primaryAccent),
                            modifier = Modifier.testTag("studio_bubble_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = palette.canvas,
                        border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth().height(132.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Glossy3DBubbleSphere(
                                sizeDp = bubbleConfig.sizeDp.dp,
                                mainColor = Color(bubbleConfig.palette.mainHex),
                                secondaryColor = Color(bubbleConfig.palette.secondaryHex),
                                rimColor = Color(bubbleConfig.palette.rimHex),
                                opacity = bubbleConfig.opacity,
                                sheenPhase = phase,
                                icon = bubbleStyleIcon(bubbleConfig.iconStyle),
                                iconTint = EspressoInk,
                                contentDescription = "Live 3D bubble preview",
                                modifier = Modifier.offset(y = bobOffset)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Bubble Glass Color", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BubblePalette.entries.forEach { bp ->
                            val selected = bubbleConfig.palette == bp
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable {
                                        onUpdateBubble(bubbleConfig.copy(paletteId = bp.id))
                                    }
                                    .testTag("bubble_color_${bp.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color(bp.mainHex))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) palette.ink else Color.White,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = bp.label,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(bp.label, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Center Charm Icon", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BubbleIconStyle.entries.forEach { style ->
                            FilterChip(
                                selected = bubbleConfig.iconStyle == style,
                                onClick = { onUpdateBubble(bubbleConfig.copy(iconStyleId = style.id)) },
                                label = { Text(style.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = bubbleStyleIcon(style),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.primarySoft,
                                    selectedLabelColor = palette.primaryAccent
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Size", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                        Text("${bubbleConfig.sizeDp} dp", style = MaterialTheme.typography.labelMedium, color = palette.inkMuted)
                    }
                    Slider(
                        value = bubbleConfig.sizeDp.toFloat(),
                        onValueChange = { onUpdateBubble(bubbleConfig.copy(sizeDp = it.roundToInt())) },
                        valueRange = 48f..92f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.primaryAccent,
                            activeTrackColor = palette.primaryMain
                        ),
                        modifier = Modifier.testTag("bubble_size_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Glass Transparency", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                        Text("${(bubbleConfig.opacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = palette.inkMuted)
                    }
                    Slider(
                        value = bubbleConfig.opacity,
                        onValueChange = { onUpdateBubble(bubbleConfig.copy(opacity = it)) },
                        valueRange = 0.55f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.tertiaryAccent,
                            activeTrackColor = palette.tertiaryMain
                        ),
                        modifier = Modifier.testTag("bubble_opacity_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gentle float animation", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                            Text("Soft bob & shifting glossy highlight", style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                        }
                        Switch(
                            checked = bubbleConfig.bobAnimation,
                            onCheckedChange = { onUpdateBubble(bubbleConfig.copy(bobAnimation = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.secondaryAccent)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Snap to screen edge", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                            Text("Auto-docks neatly after dragging", style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                        }
                        Switch(
                            checked = bubbleConfig.edgeSnap,
                            onCheckedChange = { onUpdateBubble(bubbleConfig.copy(edgeSnap = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.secondaryAccent)
                        )
                    }
                }
            }
        }
    }
}
