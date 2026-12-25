package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.FrostedFolderCard
import com.example.ui.theme.BlushPill
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LinenCard
import com.example.ui.theme.MossGreenDeep
import com.example.ui.theme.MossGreenSoft
import com.example.ui.theme.PetalPink
import com.example.ui.theme.PetalPinkDeep
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SkyMistDeep
import com.example.ui.theme.SkyMistSoft
import com.example.ui.theme.WarmIconBorder
import com.example.viewmodel.PetalKitMainState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaterTrackerScreen(
    state: PetalKitMainState,
    onLogWater: (Int) -> Unit,
    onUndoLast: () -> Unit,
    onDeleteLog: (Long) -> Unit,
    onSetGoal: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val goal = state.preferences.dailyWaterGoalMl.coerceAtLeast(500)
    val rawRatio = (state.todayWaterTotalMl.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = rawRatio,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 120f),
        label = "water_fill"
    )
    var showCustomDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero hydration vessel card
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_water_bloom_1798224955191)
                } else null

                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = LinenCard.copy(alpha = 0.92f),
                    contentPadding = 18.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(116.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Drawn rounded cup gauge with gentle wave line
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val cupPath = Path().apply {
                                    moveTo(w * 0.16f, h * 0.12f)
                                    lineTo(w * 0.84f, h * 0.12f)
                                    lineTo(w * 0.78f, h * 0.9f)
                                    quadraticTo(w * 0.5f, h * 0.96f, w * 0.22f, h * 0.9f)
                                    close()
                                }
                                drawPath(cupPath, color = SkyMistSoft)
                                clipPath(cupPath) {
                                    val fillTop = h * (0.9f - animatedFill * 0.74f)
                                    val wave = Path().apply {
                                        moveTo(0f, h)
                                        lineTo(0f, fillTop)
                                        for (x in 0..20) {
                                            val px = (x / 20f) * w
                                            val py = fillTop + sin((x / 20f) * Math.PI * 2).toFloat() * 6f
                                            lineTo(px, py)
                                        }
                                        lineTo(w, h)
                                        close()
                                    }
                                    drawPath(wave, color = SkyMist)
                                    // Tiny floating petal dot
                                    if (animatedFill > 0.08f) {
                                        drawCircle(
                                            color = PetalPink,
                                            radius = 7f,
                                            center = Offset(w * 0.62f, fillTop - 1f)
                                        )
                                    }
                                }
                                drawPath(
                                    path = cupPath,
                                    color = WarmIconBorder.copy(alpha = 0.65f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${(rawRatio * 100).toInt()}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = EspressoInk
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AsyncImage(
                                    model = R.drawable.img_water_bloom_1798224955191,
                                    contentDescription = "Water bloom icon",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Text(
                                    text = "Water Bloom",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = EspressoInk
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${state.todayWaterTotalMl} ml",
                                style = MaterialTheme.typography.headlineLarge,
                                color = SkyMistDeep
                            )
                            Text(
                                text = "of $goal ml daily goal",
                                style = MaterialTheme.typography.bodySmall,
                                color = CocoaMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val remaining = (goal - state.todayWaterTotalMl).coerceAtLeast(0)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (remaining == 0) MossGreenSoft else SkyMistSoft
                            ) {
                                Text(
                                    text = if (remaining == 0) "Daily goal complete!" else "$remaining ml left today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (remaining == 0) MossGreenDeep else SkyMistDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick add buttons
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Quick Sip", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
                        if (state.todayWaterLogs.isNotEmpty()) {
                            TextButton(
                                onClick = onUndoLast,
                                modifier = Modifier.testTag("water_undo_btn")
                            ) {
                                Icon(Icons.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Undo")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(150, 250, 350, 500).forEach { ml ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SkyMistSoft,
                                border = BorderStroke(1.dp, SkyMistDeep.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clickable { onLogWater(ml) }
                                    .testTag("water_add_${ml}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WaterDrop,
                                        contentDescription = "Add $ml ml",
                                        tint = SkyMistDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "+${ml}ml",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EspressoInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showCustomDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().testTag("water_custom_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add custom amount")
                    }
                }
            }

            // Daily Goal Picker
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text("Daily Goal", style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1500, 2000, 2500, 3000, 3500).forEach { target ->
                            FilterChip(
                                selected = goal == target,
                                onClick = { onSetGoal(target) },
                                label = { Text("${target / 1000.0}L") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyMistSoft,
                                    selectedLabelColor = SkyMistDeep
                                )
                            )
                        }
                    }
                }
            }

            // 7-day cozy pastel bar chart
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text("Last 7 Days", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
                    Spacer(modifier = Modifier.height(12.dp))
                    val maxBar = (state.weeklyWaterTotals.maxOfOrNull { it.totalMl } ?: goal).coerceAtLeast(goal)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        state.weeklyWaterTotals.forEachIndexed { idx, day ->
                            val frac = (day.totalMl.toFloat() / maxBar.toFloat()).coerceIn(0.05f, 1f)
                            val isToday = idx == state.weeklyWaterTotals.lastIndex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(88.dp)
                                ) {
                                    // Track
                                    drawRoundRect(
                                        color = BlushPill,
                                        cornerRadius = CornerRadius(12f, 12f),
                                        size = size
                                    )
                                    val barH = size.height * frac
                                    drawRoundRect(
                                        color = when {
                                            day.totalMl >= goal -> Color(0xFF93B652)
                                            isToday -> SkyMistDeep
                                            else -> SkyMist
                                        },
                                        topLeft = Offset(0f, size.height - barH),
                                        size = Size(size.width, barH),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) EspressoInk else CocoaMuted,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Today's sip log
            item {
                Text(
                    text = "Today's Sips (${state.todayWaterLogs.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = EspressoInk,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (state.todayWaterLogs.isEmpty()) {
                item {
                    FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Text(
                            text = "No water logged yet today. Tap a cup above or use the mini water bubble anytime!",
                            style = MaterialTheme.typography.bodySmall,
                            color = CocoaMuted
                        )
                    }
                }
            } else {
                items(state.todayWaterLogs, key = { it.id }) { log ->
                    val timeStr = remember(log.timestamp) {
                        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(log.timestamp))
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = LinenCard.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, WarmIconBorder.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SkyMistSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.WaterDrop,
                                    contentDescription = null,
                                    tint = SkyMistDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${log.amountMl} ml",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EspressoInk
                                )
                                Text(
                                    text = "Logged at $timeStr",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CocoaMuted
                                )
                            }
                            IconButton(onClick = { onDeleteLog(log.id) }) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete sip log",
                                    tint = PetalPinkDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomDialog) {
        var input by remember { mutableStateOf("300") }
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Custom water sip") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("Amount (ml)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ml = input.toIntOrNull()?.coerceIn(20, 2000) ?: 0
                        if (ml > 0) onLogWater(ml)
                        showCustomDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyMistDeep)
                ) {
                    Text("Log Sip")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") }
            }
        )
    }
}
