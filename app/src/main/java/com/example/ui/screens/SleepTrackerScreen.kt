package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.FrostedFolderCard
import com.example.ui.theme.LocalPetalPalette
import com.example.viewmodel.PetalKitMainState
import com.example.viewmodel.PetalKitViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SleepTrackerScreen(
    state: PetalKitMainState,
    onBack: () -> Unit,
    onStartSleep: () -> Unit,
    onWakeUp: (quality: Int, note: String) -> Unit,
    onCancelSleep: () -> Unit,
    onLogManualSleep: (bedH: Int, bedM: Int, wakeH: Int, wakeM: Int, quality: Int, note: String) -> Unit,
    onDeleteSleep: (Long) -> Unit,
    onSetGoalHours: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    val activeStart = state.preferences.activeSleepStartMs
    val isSleeping = activeStart > 0L

    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(isSleeping) {
        while (isSleeping) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    var showManualDialog by remember { mutableStateOf(false) }
    var showWakeDialog by remember { mutableStateOf(false) }

    val elapsedMin = if (isSleeping) ((nowMs - activeStart) / 60_000L).toInt().coerceAtLeast(0) else 0
    val goalMin = (state.preferences.sleepGoalHours * 60f).toInt().coerceAtLeast(240)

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("sleep_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.ink)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sleep Garden", style = MaterialTheme.typography.headlineMedium, color = palette.ink)
                        Text("Track rest & dreams offline", style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                    }
                }
            }

            // Live Overnight Sleep Timer Card
            item {
                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isSleeping) Color(0xFFEDE4F8).copy(alpha = if (palette.isDark) 0.25f else 0.92f)
                    else palette.card.copy(alpha = 0.94f),
                    contentPadding = 18.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFC5A8E0).copy(alpha = 0.30f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSleeping) Icons.Filled.NightsStay else Icons.Filled.Bedtime,
                                contentDescription = null,
                                tint = if (palette.isDark) Color(0xFFD8C2F0) else Color(0xFF5D4B8A),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (isSleeping) {
                            Text(
                                text = PetalKitViewModel.formatDuration(elapsedMin),
                                style = MaterialTheme.typography.displayLarge,
                                color = palette.ink
                            )
                            Text(
                                text = "Started at ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(activeStart))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { showWakeDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4B8A)),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.testTag("sleep_wake_btn")
                                ) {
                                    Icon(Icons.Filled.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Wake Up & Log")
                                }
                                TextButton(onClick = onCancelSleep) {
                                    Text("Cancel", color = palette.primaryAccent)
                                }
                            }
                        } else {
                            Text(
                                text = "Ready for rest?",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.ink
                            )
                            Text(
                                text = "Start when you turn off the lights, or log last night manually.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onStartSleep,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4B8A)),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.testTag("sleep_start_btn")
                                ) {
                                    Icon(Icons.Filled.Bedtime, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Start Sleep")
                                }
                                OutlinedButton(
                                    onClick = { showManualDialog = true },
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.testTag("sleep_manual_btn")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Log Manually")
                                }
                            }
                        }
                    }
                }
            }

            // Summary stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FrostedFolderCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Text("7-Night Avg", style = MaterialTheme.typography.labelMedium, color = palette.inkMuted)
                        Text(
                            text = if (state.averageSleepMinutes > 0) PetalKitViewModel.formatDuration(state.averageSleepMinutes) else "—",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.ink
                        )
                    }
                    FrostedFolderCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Text("Avg Quality", style = MaterialTheme.typography.labelMedium, color = palette.inkMuted)
                        Text(
                            text = if (state.averageSleepQuality > 0f) String.format(Locale.US, "%.1f / 5", state.averageSleepQuality) else "—",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.warmAccent
                        )
                    }
                }
            }

            // Goal chips
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Text("Nightly Sleep Goal", style = MaterialTheme.typography.titleMedium, color = palette.ink)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(6.5f, 7f, 7.5f, 8f, 9f).forEach { hrs ->
                            FilterChip(
                                selected = state.preferences.sleepGoalHours == hrs,
                                onClick = { onSetGoalHours(hrs) },
                                label = { Text("${if (hrs % 1f == 0f) hrs.toInt() else hrs}h") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFEDE4F8),
                                    selectedLabelColor = Color(0xFF5D4B8A)
                                )
                            )
                        }
                    }
                }
            }

            // 7-night sleep bar chart
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text("Last 7 Nights", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    Spacer(modifier = Modifier.height(12.dp))
                    val maxBar = (state.weeklySleepTotals.maxOfOrNull { it.durationMinutes } ?: goalMin)
                        .coerceAtLeast(goalMin + 60)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(130.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        state.weeklySleepTotals.forEachIndexed { idx, day ->
                            val frac = (day.durationMinutes.toFloat() / maxBar.toFloat()).coerceIn(0.04f, 1f)
                            val goalFrac = (goalMin.toFloat() / maxBar.toFloat()).coerceIn(0.1f, 0.95f)
                            val isToday = idx == state.weeklySleepTotals.lastIndex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Canvas(modifier = Modifier.width(24.dp).height(94.dp)) {
                                    drawRoundRect(
                                        color = palette.pill,
                                        cornerRadius = CornerRadius(12f, 12f),
                                        size = size
                                    )
                                    val barH = size.height * frac
                                    if (day.durationMinutes > 0) {
                                        drawRoundRect(
                                            color = when {
                                                day.durationMinutes >= goalMin -> palette.secondaryMain
                                                isToday -> Color(0xFF8C6FB5)
                                                else -> Color(0xFFC5A8E0)
                                            },
                                            topLeft = Offset(0f, size.height - barH),
                                            size = Size(size.width, barH),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                    }
                                    val goalY = size.height * (1f - goalFrac)
                                    drawLine(
                                        color = palette.inkMuted.copy(alpha = 0.45f),
                                        start = Offset(0f, goalY),
                                        end = Offset(size.width, goalY),
                                        strokeWidth = 2f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) palette.ink else palette.inkMuted,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Sleep history
            item {
                Text(
                    text = "Sleep History (${state.sleepLogs.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            if (state.sleepLogs.isEmpty()) {
                item {
                    FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Text(
                            text = "No nights logged yet. Tap Start Sleep tonight or Log Manually to see your chart bloom.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted
                        )
                    }
                }
            } else {
                items(state.sleepLogs, key = { it.id }) { log ->
                    val rangeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
                    val dayFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.card.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFC5A8E0).copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = Color(0xFF5D4B8A))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dayFmt.format(Date(log.wakeTimeMs))} • ${PetalKitViewModel.formatDuration(log.durationMinutes)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.ink
                                )
                                Text(
                                    text = "${rangeFmt.format(Date(log.bedTimeMs))} → ${rangeFmt.format(Date(log.wakeTimeMs))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkMuted
                                )
                                if (log.note.isNotBlank()) {
                                    Text(log.note, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
                                }
                                Row(modifier = Modifier.padding(top = 2.dp)) {
                                    repeat(5) { idx ->
                                        Icon(
                                            imageVector = if (idx < log.quality) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                            contentDescription = null,
                                            tint = palette.warmMain,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { onDeleteSleep(log.id) }) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete sleep log",
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWakeDialog) {
        var quality by remember { mutableIntStateOf(4) }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWakeDialog = false },
            title = { Text("Good morning!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "You slept for ${PetalKitViewModel.formatDuration(elapsedMin)}. How rested do you feel?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { quality = star }) {
                                Icon(
                                    imageVector = if (star <= quality) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "$star stars",
                                    tint = palette.warmMain,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Dream or note (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onWakeUp(quality, note)
                        showWakeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4B8A))
                ) { Text("Save Night") }
            },
            dismissButton = {
                TextButton(onClick = { showWakeDialog = false }) { Text("Keep sleeping") }
            }
        )
    }

    if (showManualDialog) {
        var bedH by remember { mutableIntStateOf(23) }
        var bedM by remember { mutableIntStateOf(0) }
        var wakeH by remember { mutableIntStateOf(7) }
        var wakeM by remember { mutableIntStateOf(0) }
        var quality by remember { mutableIntStateOf(4) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Log Sleep Manually") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bedtime", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SleepTimeStepper("Hour", bedH.toString().padStart(2, '0'), { bedH = (bedH + 23) % 24 }, { bedH = (bedH + 1) % 24 })
                        Text(":", style = MaterialTheme.typography.headlineMedium)
                        SleepTimeStepper("Min", bedM.toString().padStart(2, '0'), { bedM = (bedM + 45) % 60 }, { bedM = (bedM + 15) % 60 })
                    }
                    Text("Wake time", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SleepTimeStepper("Hour", wakeH.toString().padStart(2, '0'), { wakeH = (wakeH + 23) % 24 }, { wakeH = (wakeH + 1) % 24 })
                        Text(":", style = MaterialTheme.typography.headlineMedium)
                        SleepTimeStepper("Min", wakeM.toString().padStart(2, '0'), { wakeM = (wakeM + 45) % 60 }, { wakeM = (wakeM + 15) % 60 })
                    }
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { quality = star }) {
                                Icon(
                                    imageVector = if (star <= quality) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "$star stars",
                                    tint = palette.warmMain
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLogManualSleep(bedH, bedM, wakeH, wakeM, quality, note)
                        showManualDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4B8A))
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SleepTimeStepper(label: String, value: String, onDec: () -> Unit, onInc: () -> Unit) {
    val palette = LocalPetalPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDec) { Icon(Icons.Filled.Remove, contentDescription = "Decrease $label") }
            Surface(shape = RoundedCornerShape(12.dp), color = palette.pill) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            IconButton(onClick = onInc) { Icon(Icons.Filled.Add, contentDescription = "Increase $label") }
        }
    }
}
