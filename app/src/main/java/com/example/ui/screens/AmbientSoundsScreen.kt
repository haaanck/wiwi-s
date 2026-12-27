package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AmbientLayer
import com.example.audio.AmbientPreset
import com.example.audio.AmbientSoundState
import com.example.ui.components.FrostedFolderCard
import com.example.ui.theme.LocalPetalPalette
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private data class LayerVisual(
    val icon: ImageVector,
    val accent: Color,
    val softBg: Color
)

@Composable
private fun ambientLayerVisual(layer: AmbientLayer): LayerVisual {
    val p = LocalPetalPalette.current
    return when (layer) {
        AmbientLayer.RAIN -> LayerVisual(Icons.Filled.WaterDrop, p.tertiaryAccent, p.tertiarySoft)
        AmbientLayer.WIND -> LayerVisual(Icons.Filled.Air, p.secondaryAccent, p.secondarySoft)
        AmbientLayer.STREAM -> LayerVisual(
            Icons.Filled.Water,
            if (p.isDark) Color(0xFF9ACBD6) else Color(0xFF2E6E7E),
            if (p.isDark) Color(0xFF233840) else Color(0xFFE0F1F5)
        )
        AmbientLayer.FIRE -> LayerVisual(Icons.Filled.LocalFireDepartment, p.warmAccent, p.warmSoft)
        AmbientLayer.CRICKETS -> LayerVisual(
            Icons.Filled.Bedtime,
            if (p.isDark) Color(0xFFD2B8F2) else Color(0xFF634C91),
            if (p.isDark) Color(0xFF332844) else Color(0xFFEDE4F8)
        )
        AmbientLayer.BROWN -> LayerVisual(Icons.Filled.Spa, p.primaryAccent, p.primarySoft)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmbientSoundsScreen(
    state: AmbientSoundState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleLayer: (AmbientLayer) -> Unit,
    onLayerVolumeChange: (AmbientLayer, Float) -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
    onApplyPreset: (AmbientPreset) -> Unit,
    onClearAll: () -> Unit,
    onSetTimerMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    val waveTransition = rememberInfiniteTransition(label = "ambient_wave")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_wave_phase"
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("ambient_back_btn")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = palette.ink
                            )
                        }
                        Column {
                            Text(
                                "Ambient Sounds",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.ink
                            )
                            Text(
                                "Offline calm & focus soundscapes",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.secondarySoft,
                        border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.CloudOff,
                                contentDescription = "Offline synthesized audio",
                                tint = palette.secondaryAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                "Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondaryAccent
                            )
                        }
                    }
                }
            }

            // Hero Player + Live Wave Visualizer Card
            item {
                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (state.isPlaying) {
                        palette.tertiarySoft.copy(alpha = 0.92f)
                    } else {
                        palette.card.copy(alpha = 0.92f)
                    },
                    contentPadding = 18.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isPlaying) "Playing Now" else "Ready to Relax",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (state.isPlaying) palette.tertiaryAccent else palette.inkMuted
                            )
                            Text(
                                text = state.activeSummary,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.ink
                            )
                        }
                        Button(
                            onClick = onTogglePlayPause,
                            shape = CircleShape,
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isPlaying) palette.primaryAccent else palette.tertiaryAccent,
                                contentColor = if (palette.isDark) palette.canvas else Color.White
                            ),
                            modifier = Modifier
                                .size(58.dp)
                                .testTag("ambient_play_pause_btn")
                        ) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (state.isPlaying) "Pause ambient sounds" else "Play ambient sounds",
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Soft animated multi-wave canvas
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.canvas.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                            val w = size.width
                            val h = size.height
                            val midY = h / 2f
                            val ampScale = if (state.isPlaying) (0.35f + state.masterVolume * 0.65f) else 0.16f

                            val colors = listOf(
                                palette.tertiaryMain.copy(alpha = 0.78f),
                                palette.primaryMain.copy(alpha = 0.56f),
                                palette.secondaryMain.copy(alpha = 0.52f)
                            )
                            colors.forEachIndexed { idx, color ->
                                val path = Path()
                                val freq = 2.0f + idx * 0.85f
                                val phaseShift = wavePhase * (if (idx % 2 == 0) 1f else -1f) + idx * 1.1f
                                val amp = (h * (0.28f - idx * 0.05f)) * ampScale
                                val steps = 64
                                for (i in 0..steps) {
                                    val x = w * (i / steps.toFloat())
                                    val norm = i / steps.toFloat()
                                    // Taper edges softly
                                    val envelope = sin(norm * PI).toFloat()
                                    val y = midY + sin(norm * freq * 2.0 * PI + phaseShift).toFloat() * amp * envelope
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(
                                    path = path,
                                    color = color,
                                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Master Volume
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.VolumeUp,
                            contentDescription = "Master volume",
                            tint = palette.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Master Volume",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.ink,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${(state.masterVolume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.tertiaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = state.masterVolume,
                        onValueChange = onMasterVolumeChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.tertiaryAccent,
                            activeTrackColor = palette.tertiaryMain
                        ),
                        modifier = Modifier.testTag("ambient_master_volume_slider")
                    )
                }
            }

            // Quick Mix Presets
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text("Cozy Mixes", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    Text(
                        "One-tap blends crafted for focus, reading & rest",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AmbientPreset.ALL.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { preset ->
                                    val selected = state.activePresetId == preset.id
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (selected) palette.primarySoft else palette.pill,
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) palette.primaryAccent else palette.iconBorder.copy(alpha = 0.2f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onApplyPreset(preset) }
                                            .testTag("ambient_preset_${preset.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.GraphicEq,
                                                contentDescription = null,
                                                tint = if (selected) palette.primaryAccent else palette.inkMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text(
                                                    preset.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = palette.ink,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    preset.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.inkMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Individual Sound Layers Mixer
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Layer Mixer", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                            Text(
                                "Blend multiple nature sounds together",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                        if (state.activeCount > 0) {
                            TextButton(
                                onClick = onClearAll,
                                modifier = Modifier.testTag("ambient_clear_btn")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", color = palette.primaryAccent)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AmbientLayer.entries.forEach { layer ->
                            val vol = state.levels[layer] ?: 0f
                            val isOn = vol > 0.01f
                            val visual = ambientLayerVisual(layer)

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isOn) visual.softBg.copy(alpha = 0.85f) else palette.pill.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    width = if (isOn) 1.5.dp else 1.dp,
                                    color = if (isOn) visual.accent.copy(alpha = 0.55f) else palette.iconBorder.copy(alpha = 0.18f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ambient_layer_card_${layer.id}")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onToggleLayer(layer) }
                                            .testTag("ambient_layer_toggle_${layer.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    if (isOn) palette.card else palette.card.copy(alpha = 0.65f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = visual.icon,
                                                contentDescription = layer.title,
                                                tint = if (isOn) visual.accent else palette.inkMuted,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = layer.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.ink,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = layer.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.inkMuted
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isOn) visual.accent.copy(alpha = 0.16f) else palette.card.copy(alpha = 0.6f)
                                        ) {
                                            Text(
                                                text = if (isOn) "${(vol * 100).roundToInt()}%" else "Off",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isOn) visual.accent else palette.inkMuted,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Slider(
                                        value = vol,
                                        onValueChange = { onLayerVolumeChange(layer, it) },
                                        valueRange = 0f..1f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = if (isOn) visual.accent else palette.inkMuted,
                                            activeTrackColor = visual.accent,
                                            inactiveTrackColor = palette.card.copy(alpha = 0.85f)
                                        ),
                                        modifier = Modifier.testTag("ambient_layer_slider_${layer.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional Gentle Fade-Out Sleep / Focus Timer (1 min minimum)
            item {
                val timerActive = state.timerMinutesTotal > 0
                val remM = state.timerSecondsRemaining / 60
                val remS = state.timerSecondsRemaining % 60

                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = palette.warmAccent, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Fade-Out Timer", style = MaterialTheme.typography.titleMedium, color = palette.ink)
                                Text(
                                    text = if (timerActive) {
                                        "Stops in ${String.format(Locale.US, "%02d:%02d", remM, remS)}"
                                    } else {
                                        "Continuous playback until paused"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (timerActive) palette.warmAccent else palette.inkMuted
                                )
                            }
                        }
                        if (timerActive) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onSetTimerMinutes((state.timerMinutesTotal - 1).coerceAtLeast(1)) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("-1m")
                                }
                                OutlinedButton(
                                    onClick = { onSetTimerMinutes((state.timerMinutesTotal + 1).coerceAtMost(180)) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("+1m")
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0 to "Off", 1 to "1m", 5 to "5m", 15 to "15m", 30 to "30m", 60 to "60m")
                            .forEach { (mins, label) ->
                                FilterChip(
                                    selected = state.timerMinutesTotal == mins,
                                    onClick = { onSetTimerMinutes(mins) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.warmSoft,
                                        selectedLabelColor = palette.warmAccent
                                    ),
                                    modifier = Modifier.testTag("ambient_timer_${mins}m")
                                )
                            }
                    }
                }
            }
        }
    }
}
