package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Circle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.audio.AmbientSoundState
import com.example.data.ChecklistItemEntity
import com.example.data.MoodEntryEntity
import com.example.ui.components.FrostedFolderCard
import com.example.ui.components.Glossy3DBubbleSphere
import com.example.ui.theme.LocalPetalPalette
import com.example.viewmodel.PetalKitViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
private fun ToolHeader(title: String, subtitle: String, onBack: () -> Unit) {
    val palette = LocalPetalPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.ink)
        }
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = palette.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
        }
    }
}

@Composable
private fun AmbientSoundQuickBar(
    ambientState: AmbientSoundState,
    onTogglePlayPause: () -> Unit,
    onOpenMixer: () -> Unit
) {
    val palette = LocalPetalPalette.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (ambientState.isPlaying) palette.tertiarySoft.copy(alpha = 0.92f) else palette.card.copy(alpha = 0.92f),
        border = BorderStroke(
            1.dp,
            if (ambientState.isPlaying) palette.tertiaryAccent.copy(alpha = 0.4f) else palette.iconBorder.copy(alpha = 0.2f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenMixer() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Filled.GraphicEq,
                contentDescription = "Ambient sound mixer",
                tint = if (ambientState.isPlaying) palette.tertiaryAccent else palette.inkMuted,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (ambientState.isPlaying) "Soundscape playing" else "Add ambient sound",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink
                )
                Text(
                    text = ambientState.activeSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )
            }
            IconButton(onClick = onTogglePlayPause) {
                Icon(
                    imageVector = if (ambientState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (ambientState.isPlaying) "Pause ambient sounds" else "Play ambient sounds",
                    tint = palette.tertiaryAccent
                )
            }
        }
    }
}

// 1. TEA & FOCUS TIMER
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeaFocusTimerScreen(
    ambientState: AmbientSoundState,
    onToggleAmbientPlayPause: () -> Unit,
    onOpenAmbientSounds: () -> Unit,
    onBack: () -> Unit,
    onTimerFinished: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    var selectedLabel by remember { mutableStateOf("Mint Tea") }
    var totalSeconds by remember { mutableIntStateOf(5 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(5 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                running = false
                onTimerFinished(selectedLabel)
            }
        }
    }

    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ToolHeader("Tea & Focus Timer", "Gentle offline countdown chimes", onBack) }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                drawArc(
                                    color = palette.pill,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 18f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = palette.secondaryMain,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 18f, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.LocalCafe, contentDescription = null, tint = palette.secondaryAccent, modifier = Modifier.size(24.dp))
                                Text(
                                    text = String.format(Locale.US, "%02d:%02d", mins, secs),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = palette.ink
                                )
                                Text(selectedLabel, style = MaterialTheme.typography.labelMedium, color = palette.inkMuted)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    if (remainingSeconds == 0) remainingSeconds = totalSeconds
                                    running = !running
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.secondaryAccent),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Icon(if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (running) "Pause" else "Start")
                            }
                            OutlinedButton(
                                onClick = {
                                    running = false
                                    remainingSeconds = totalSeconds
                                },
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset")
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        // Fine 1-minute stepper (minimum 1 minute)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    running = false
                                    val newMins = (totalSeconds / 60 - 1).coerceAtLeast(1)
                                    totalSeconds = newMins * 60
                                    remainingSeconds = totalSeconds
                                    selectedLabel = "Custom"
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("-1m")
                            }
                            Text(
                                text = "${totalSeconds / 60} min",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink
                            )
                            OutlinedButton(
                                onClick = {
                                    running = false
                                    val newMins = (totalSeconds / 60 + 1).coerceAtMost(180)
                                    totalSeconds = newMins * 60
                                    remainingSeconds = totalSeconds
                                    selectedLabel = "Custom"
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("+1m")
                            }
                        }
                    }
                }
            }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text("Presets", style = MaterialTheme.typography.titleMedium, color = palette.ink)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Quick" to 1, "Mint Tea" to 3, "Steep" to 5, "Stretch" to 10, "Focus" to 25, "Deep Work" to 45)
                            .forEach { (label, m) ->
                                FilterChip(
                                    selected = selectedLabel == label,
                                    onClick = {
                                        running = false
                                        selectedLabel = label
                                        totalSeconds = m * 60
                                        remainingSeconds = m * 60
                                    },
                                    label = { Text("$label (${m}m)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.secondarySoft,
                                        selectedLabelColor = palette.secondaryAccent
                                    )
                                )
                            }
                    }
                }
            }
            item {
                AmbientSoundQuickBar(
                    ambientState = ambientState,
                    onTogglePlayPause = onToggleAmbientPlayPause,
                    onOpenMixer = onOpenAmbientSounds
                )
            }
        }
    }
}

// 2. QUICK CHECKLIST
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChecklistToolScreen(
    items: List<ChecklistItemEntity>,
    onBack: () -> Unit,
    onAddItem: (String, String) -> Unit,
    onToggleItem: (ChecklistItemEntity) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    var inputText by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("Groceries") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { ToolHeader("Quick Checklist", "Offline lists & daily errands", onBack) }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            label = { Text("Add an item…") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    onAddItem(inputText, selectedTag)
                                    inputText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add item")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Groceries", "Routine", "Ideas", "Home").forEach { tag ->
                            FilterChip(
                                selected = selectedTag == tag,
                                onClick = { selectedTag = tag },
                                label = { Text(tag) }
                            )
                        }
                    }
                }
            }
            if (items.any { it.isDone }) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onClearCompleted) {
                            Text("Clear checked", color = palette.primaryAccent)
                        }
                    }
                }
            }
            items(items, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.card.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth().clickable { onToggleItem(item) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            contentDescription = if (item.isDone) "Checked" else "Unchecked",
                            tint = if (item.isDone) palette.secondaryAccent else palette.inkMuted
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (item.isDone) palette.inkMuted else palette.ink,
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(item.tag, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
                        }
                        IconButton(onClick = { onDeleteItem(item.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = palette.primaryAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// 3. MOOD & GRATITUDE CHECK-IN
private data class MoodChoice(val key: String, val label: String, val icon: ImageVector, val color: Color)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodToolScreen(
    entries: List<MoodEntryEntity>,
    onBack: () -> Unit,
    onSaveMood: (String, String) -> Unit,
    onDeleteMood: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    val choices = listOf(
        MoodChoice("happy", "Happy", Icons.Filled.SentimentVerySatisfied, palette.warmMain),
        MoodChoice("calm", "Calm", Icons.Filled.Spa, palette.secondaryMain),
        MoodChoice("cozy", "Cozy", Icons.Filled.Favorite, palette.primaryMain),
        MoodChoice("focused", "Focused", Icons.Filled.SentimentSatisfied, palette.tertiaryMain),
        MoodChoice("sleepy", "Sleepy", Icons.Filled.Bedtime, Color(0xFFC5A8E0)),
        MoodChoice("stressed", "Low", Icons.Filled.SentimentDissatisfied, Color(0xFFC9B8AA))
    )
    var selectedMood by remember { mutableStateOf("calm") }
    var note by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { ToolHeader("Mood & Gratitude", "Cozy offline daily check-in", onBack) }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text("How are you feeling?", style = MaterialTheme.typography.titleMedium, color = palette.ink)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        choices.forEach { mood ->
                            val selected = selectedMood == mood.key
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) mood.color.copy(alpha = 0.35f) else palette.pill,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) mood.color else palette.iconBorder.copy(alpha = 0.2f)),
                                modifier = Modifier.clickable { selectedMood = mood.key }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(mood.icon, contentDescription = null, tint = palette.ink, modifier = Modifier.size(18.dp))
                                    Text(mood.label, style = MaterialTheme.typography.labelMedium, color = palette.ink)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("One thing I'm grateful for…") },
                        minLines = 2,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSaveMood(selectedMood, note)
                            note = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Check-In")
                    }
                }
            }
            items(entries, key = { it.id }) { entry ->
                val mood = choices.firstOrNull { it.key == entry.moodKey }
                    ?: MoodChoice("neutral", entry.moodKey, Icons.Filled.SentimentNeutral, palette.pill)
                Surface(
                    shape = RoundedCornerShape(18.dp),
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
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(mood.color.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(mood.icon, contentDescription = null, tint = palette.ink, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mood.label, style = MaterialTheme.typography.titleSmall, color = palette.ink)
                            if (entry.gratitudeNote.isNotBlank()) {
                                Text(entry.gratitudeNote, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                            }
                            Text(PetalKitViewModel.formatRelativeTime(entry.createdAt), style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
                        }
                        IconButton(onClick = { onDeleteMood(entry.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete check-in", tint = palette.primaryAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// 4. BOX BREATHE 4-4-4-4
@Composable
fun BoxBreatheScreen(
    ambientState: AmbientSoundState,
    onToggleAmbientPlayPause: () -> Unit,
    onOpenAmbientSounds: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    var running by remember { mutableStateOf(false) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var cycles by remember { mutableIntStateOf(0) }
    val steps = listOf("Inhale slowly", "Hold gently", "Exhale softly", "Rest & hold")

    LaunchedEffect(running) {
        while (running) {
            delay(4000L)
            stepIndex = (stepIndex + 1) % 4
            if (stepIndex == 0) cycles += 1
        }
    }

    val targetSize by animateDpAsState(
        targetValue = when {
            !running -> 118.dp
            stepIndex == 0 || stepIndex == 1 -> 182.dp
            else -> 104.dp
        },
        animationSpec = tween(durationMillis = if (running) 3800 else 600),
        label = "breathe_orb"
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ToolHeader("Box Breathe", "4-4-4-4 calming bubble pacer", onBack)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 84.dp),
                contentAlignment = Alignment.Center
            ) {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 28.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(modifier = Modifier.size(216.dp), contentAlignment = Alignment.Center) {
                            Glossy3DBubbleSphere(
                                sizeDp = targetSize,
                                mainColor = palette.tertiaryMain,
                                secondaryColor = palette.primarySoft,
                                rimColor = palette.secondaryMain,
                                sheenPhase = stepIndex.toFloat(),
                                icon = Icons.Filled.Spa,
                                iconTint = palette.ink,
                                contentDescription = "Breathing bubble"
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (running) steps[stepIndex] else "Tap Start to begin",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.ink,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Completed cycles: $cycles",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                if (!running) {
                                    stepIndex = 0
                                    running = true
                                } else {
                                    running = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.tertiaryAccent),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(if (running) "Pause" else "Start Breathing")
                        }
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 86.dp)) {
                AmbientSoundQuickBar(
                    ambientState = ambientState,
                    onTogglePlayPause = onToggleAmbientPlayPause,
                    onOpenMixer = onOpenAmbientSounds
                )
            }
        }
    }
}

// 5. SPLIT & TIP CALCULATOR
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplitTipScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalPetalPalette.current
    var billInput by remember { mutableStateOf("120") }
    var tipPercent by remember { mutableIntStateOf(10) }
    var people by remember { mutableIntStateOf(2) }

    val bill = billInput.toDoubleOrNull() ?: 0.0
    val tip = bill * (tipPercent / 100.0)
    val total = bill + tip
    val each = if (people > 0) total / people else total

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ToolHeader("Split & Tip", "Quick offline café bill splitter", onBack) }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    OutlinedTextField(
                        value = billInput,
                        onValueChange = { billInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                        label = { Text("Total bill") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Tip %", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0, 5, 10, 15, 20).forEach { pct ->
                            FilterChip(
                                selected = tipPercent == pct,
                                onClick = { tipPercent = pct },
                                label = { Text("$pct%") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Split between", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { if (people > 1) people-- }, shape = RoundedCornerShape(14.dp)) { Text("-") }
                        Text("$people people", style = MaterialTheme.typography.titleMedium, color = palette.ink)
                        OutlinedButton(onClick = { if (people < 20) people++ }, shape = RoundedCornerShape(14.dp)) { Text("+") }
                    }
                }
            }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), containerColor = palette.warmSoft, contentPadding = 18.dp) {
                    Text("Per Person", style = MaterialTheme.typography.labelLarge, color = palette.warmAccent)
                    Text(
                        text = String.format(Locale.US, "%.2f", each),
                        style = MaterialTheme.typography.displayLarge,
                        color = palette.ink
                    )
                    Text(
                        text = "Tip: ${String.format(Locale.US, "%.2f", tip)} • Total: ${String.format(Locale.US, "%.2f", total)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted
                    )
                }
            }
        }
    }
}

// 6. SMART UNIT CONVERTER
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnitConverterScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalPetalPalette.current
    val modes = listOf("ml ↔ cups", "°C ↔ °F", "km ↔ mi", "kg ↔ lb")
    var mode by remember { mutableStateOf(modes.first()) }
    var input by remember { mutableStateOf("250") }
    var reverse by remember { mutableStateOf(false) }

    val v = input.toDoubleOrNull() ?: 0.0
    val (fromUnit, toUnit, result) = when (mode) {
        "ml ↔ cups" -> if (!reverse) Triple("ml", "cups", v / 240.0) else Triple("cups", "ml", v * 240.0)
        "°C ↔ °F" -> if (!reverse) Triple("°C", "°F", v * 9.0 / 5.0 + 32.0) else Triple("°F", "°C", (v - 32.0) * 5.0 / 9.0)
        "km ↔ mi" -> if (!reverse) Triple("km", "mi", v * 0.621371) else Triple("mi", "km", v / 0.621371)
        else -> if (!reverse) Triple("kg", "lb", v * 2.20462) else Triple("lb", "kg", v / 2.20462)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ToolHeader("Unit Converter", "Everyday offline conversions", onBack) }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        modes.forEach { m ->
                            FilterChip(
                                selected = mode == m,
                                onClick = { mode = m; reverse = false },
                                label = { Text(m) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' }.take(9) },
                            label = { Text("Value ($fromUnit)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { reverse = !reverse }) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Swap units", tint = palette.primaryAccent)
                        }
                    }
                }
            }
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), containerColor = palette.tertiarySoft, contentPadding = 18.dp) {
                    Text("Result", style = MaterialTheme.typography.labelLarge, color = palette.tertiaryAccent)
                    Text(
                        text = "${String.format(Locale.US, "%.2f", result)} $toUnit",
                        style = MaterialTheme.typography.displayLarge,
                        color = palette.ink
                    )
                    Text(
                        text = "$input $fromUnit = ${String.format(Locale.US, "%.2f", result)} $toUnit",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
