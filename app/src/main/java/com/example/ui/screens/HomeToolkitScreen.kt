package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.AmbientSoundState
import com.example.data.AppTab
import com.example.data.CustomToolSlotEntity
import com.example.data.SpeechLanguage
import com.example.data.SubScreen
import com.example.data.TranscriptEntity
import com.example.ui.components.FrostedFolderCard
import com.example.ui.components.PastelIconTile
import com.example.ui.components.slotIconColor
import com.example.ui.components.slotTintPair
import com.example.ui.theme.LocalPetalPalette
import com.example.viewmodel.PetalKitMainState
import com.example.viewmodel.PetalKitViewModel

@Composable
fun HomeToolkitScreen(
    state: PetalKitMainState,
    ambientState: AmbientSoundState,
    isOverlayBubbleActive: Boolean,
    onOpenTab: (AppTab) -> Unit,
    onOpenSubScreen: (SubScreen) -> Unit,
    onQuickSip: () -> Unit,
    onToggleAmbientPlayPause: () -> Unit,
    onToggleFloatingBubble: () -> Unit,
    onOpenTranscript: (TranscriptEntity) -> Unit,
    onAddToolSlotRequested: () -> Unit,
    onUpdateToolSlot: (CustomToolSlotEntity) -> Unit,
    onDeleteToolSlot: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    var activeSlotDialog by remember { mutableStateOf<CustomToolSlotEntity?>(null) }

    val recentTranscripts = remember(state.transcripts) {
        state.transcripts.take(3)
    }

    val isSleeping = state.preferences.activeSleepStartMs > 0L
    val latestSleep = state.sleepLogs.firstOrNull()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimal cozy header (time, date, and search bar remain removed as requested)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "wiwi's",
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.ink
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { onOpenSubScreen(SubScreen.THEMES) },
                            modifier = Modifier.testTag("home_themes_icon_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = "Themes & bubble customization",
                                tint = palette.primaryAccent
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.secondarySoft.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudOff,
                                    contentDescription = "Offline mode active",
                                    tint = palette.secondaryAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Offline Ready",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.secondaryAccent
                                )
                            }
                        }
                    }
                }
            }

            // Core Toolkit folder (no Languages section as requested)
            item {
                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 14.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PastelIconTile(
                            icon = Icons.Filled.Mic,
                            label = "Speech",
                            accentColor = palette.primaryAccent,
                            tintBackground = palette.primarySoft,
                            onClick = { onOpenTab(AppTab.VOICE) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_speech"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.WaterDrop,
                            label = "Water",
                            accentColor = palette.tertiaryAccent,
                            tintBackground = palette.tertiarySoft,
                            badgeText = "${state.todayWaterLogs.size}",
                            onClick = { onOpenTab(AppTab.WATER) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_water"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.Bedtime,
                            label = "Sleep",
                            accentColor = Color(0xFF6C4B94),
                            tintBackground = if (palette.isDark) Color(0xFF3E3054) else Color(0xFFEDE4F8),
                            badgeText = if (isSleeping) "Zzz" else null,
                            onClick = { onOpenSubScreen(SubScreen.SLEEP) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_sleep"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.Palette,
                            label = "Themes",
                            accentColor = palette.warmAccent,
                            tintBackground = palette.warmSoft,
                            onClick = { onOpenSubScreen(SubScreen.THEMES) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_themes"
                        )
                    }
                }
            }

            // Featured Speech Studio Card
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_voice_blossom_1798224953689)
                } else null

                FrostedFolderCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTab(AppTab.VOICE) }
                        .testTag("home_speech_hero_card"),
                    containerColor = palette.primarySoft.copy(alpha = 0.88f),
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_voice_blossom_1798224953689,
                            contentDescription = "Blooming microphone illustration",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Speech Studio",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.ink
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Dictate or upload audio in English, Français & Moroccan Darija.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onOpenTab(AppTab.VOICE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primaryAccent,
                                    contentColor = if (palette.isDark) palette.canvas else Color.White
                                ),
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("home_start_dictation_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Mic & Upload", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Quick Water Hydration Peek
            item {
                val goal = state.preferences.dailyWaterGoalMl.coerceAtLeast(1)
                val progress = (state.todayWaterTotalMl.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
                val waterPreview = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_water_bloom_1798224955191)
                } else null

                FrostedFolderCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTab(AppTab.WATER) }
                        .testTag("home_water_peek_card"),
                    containerColor = palette.tertiarySoft.copy(alpha = 0.88f),
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_water_bloom_1798224955191,
                            contentDescription = "Water glass with pink petal",
                            placeholder = waterPreview,
                            error = waterPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Today's Water",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink
                                )
                                Text(
                                    text = "${state.todayWaterTotalMl} / $goal ml",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.tertiaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = palette.tertiaryAccent,
                                trackColor = palette.card.copy(alpha = 0.72f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = palette.tertiaryAccent,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { onQuickSip() }
                                .testTag("home_quick_sip_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+250",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (palette.isDark) palette.canvas else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Sleep Garden Peek Card
            item {
                val sleepBg = if (palette.isDark) Color(0xFF332844) else Color(0xFFEEE5FA)
                val sleepAccent = if (palette.isDark) Color(0xFFD2B8F2) else Color(0xFF6C4B94)
                val sleepGoalMins = (state.preferences.sleepGoalHours * 60f).toInt().coerceAtLeast(60)
                val sleepProgress = (state.averageSleepMinutes.toFloat() / sleepGoalMins.toFloat()).coerceIn(0f, 1f)

                FrostedFolderCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSubScreen(SubScreen.SLEEP) }
                        .testTag("home_sleep_peek_card"),
                    containerColor = sleepBg.copy(alpha = 0.9f),
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.card.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bedtime,
                                contentDescription = "Sleep Garden",
                                tint = sleepAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sleep Garden",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink
                                )
                                Text(
                                    text = when {
                                        isSleeping -> "Sleeping…"
                                        latestSleep != null -> "Last ${PetalKitViewModel.formatDuration(latestSleep.durationMinutes)}"
                                        else -> "Goal ${state.preferences.sleepGoalHours}h"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = sleepAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when {
                                    isSleeping -> "Tap to wake up & save your sleep log"
                                    state.averageSleepMinutes > 0 ->
                                        "7-night avg: ${PetalKitViewModel.formatDuration(state.averageSleepMinutes)}"
                                    else -> "Track bedtime, wake-up, quality & weekly trends"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                            if (state.averageSleepMinutes > 0 && !isSleeping) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { sleepProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = sleepAccent,
                                    trackColor = palette.card.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }
            }

            // Ambient Sounds Quick Peek Card
            item {
                val soundsBg = if (palette.isDark) Color(0xFF233840) else Color(0xFFE3F2F2)
                val soundsAccent = if (palette.isDark) Color(0xFF9ACBD6) else Color(0xFF2E6E7E)

                FrostedFolderCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSubScreen(SubScreen.SOUNDS) }
                        .testTag("home_ambient_peek_card"),
                    containerColor = soundsBg.copy(alpha = 0.9f),
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.card.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "Ambient Sounds",
                                tint = soundsAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ambient Sounds",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink
                                )
                                Text(
                                    text = if (ambientState.isPlaying) "Playing" else "Offline",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = soundsAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = ambientState.activeSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = soundsAccent,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { onToggleAmbientPlayPause() }
                                .testTag("home_ambient_play_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (ambientState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (ambientState.isPlaying) "Pause ambient sounds" else "Play ambient sounds",
                                    tint = if (palette.isDark) palette.canvas else Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Mini Tools Grid (6 working offline demo tools + Chimes + 3D Bubble toggle)
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text(
                        text = "Mini Tools",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink
                    )
                    Text(
                        text = "Cozy offline utilities ready to use right now",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PastelIconTile(
                            icon = Icons.Filled.Timer,
                            label = "Tea Timer",
                            accentColor = palette.warmAccent,
                            tintBackground = palette.warmSoft,
                            onClick = { onOpenSubScreen(SubScreen.TIMER) },
                            modifier = Modifier.weight(1f),
                            testTag = "tool_tile_timer"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.Checklist,
                            label = "Checklist",
                            accentColor = palette.secondaryAccent,
                            tintBackground = palette.secondarySoft,
                            badgeText = state.checklistItems.count { !it.isDone }.takeIf { it > 0 }?.toString(),
                            onClick = { onOpenSubScreen(SubScreen.CHECKLIST) },
                            modifier = Modifier.weight(1f),
                            testTag = "tool_tile_checklist"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.Mood,
                            label = "Mood",
                            accentColor = palette.primaryAccent,
                            tintBackground = palette.primarySoft,
                            onClick = { onOpenSubScreen(SubScreen.MOOD) },
                            modifier = Modifier.weight(1f),
                            testTag = "tool_tile_mood"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.SelfImprovement,
                            label = "Breathe",
                            accentColor = palette.tertiaryAccent,
                            tintBackground = palette.tertiarySoft,
                            onClick = { onOpenSubScreen(SubScreen.BREATHE) },
                            modifier = Modifier.weight(1f),
                            testTag = "tool_tile_breathe"
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PastelIconTile(
                            icon = Icons.Filled.Calculate,
                            label = "Split & Tip",
                            accentColor = palette.primaryAccent,
                            tintBackground = palette.primarySoft,
                            onClick = { onOpenSubScreen(SubScreen.SPLIT_CALC) },
                            modifier = Modifier.weight(1f),
                            testTag = "tool_tile_split"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.Straighten,
                            label = "Units",
                            accentColor = palette.tertiaryAccent,
                            tintBackground = palette.tertiarySoft,
                            onClick = { onOpenSubScreen(SubScreen.UNITS) },
                            modifier = Modifier.weight(1f),
                            testTag = "tool_tile_units"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.NotificationsActive,
                            label = "Chimes",
                            accentColor = palette.warmAccent,
                            tintBackground = palette.warmSoft,
                            onClick = { onOpenTab(AppTab.REMINDERS) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_reminders"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.BubbleChart,
                            label = if (isOverlayBubbleActive || state.preferences.showMiniBubbles) "Bubble On" else "3D Bubble",
                            accentColor = palette.secondaryAccent,
                            tintBackground = palette.secondarySoft,
                            badgeText = if (isOverlayBubbleActive) "3D" else null,
                            onClick = onToggleFloatingBubble,
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_bubbles"
                        )
                    }
                }
            }

            // Expandable Future Toolkit Slots section
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Expandable Toolkit",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.ink
                            )
                            Text(
                                text = "Custom slots saved for tools you'll add next",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                        IconButton(
                            onClick = onAddToolSlotRequested,
                            modifier = Modifier.testTag("toolkit_add_slot_icon_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add new toolkit slot",
                                tint = palette.ink
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (state.customToolSlots.isEmpty()) {
                        Text(
                            text = "Tap + to reserve a slot for your next tool idea.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.customToolSlots.forEach { slot ->
                                val (_, bg) = slotTintPair(slot.tintKey)
                                val iconTint = slotIconColor(slot.tintKey)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.pill.copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeSlotDialog = slot }
                                        .testTag("toolkit_slot_${slot.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Extension,
                                                contentDescription = null,
                                                tint = iconTint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = slot.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = slot.quickNote.ifBlank { slot.description },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.inkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent saved voice notes
            if (recentTranscripts.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Transcripts",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                items(recentTranscripts, key = { it.id }) { item ->
                    val lang = SpeechLanguage.fromCode(item.languageCode)
                    FrostedFolderCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTranscript(item) },
                        contentPadding = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.primarySoft
                            ) {
                                Text(
                                    text = lang.shortBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.primaryAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = palette.secondaryAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Offline • ${PetalKitViewModel.formatRelativeTime(item.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                }
            }
        }
    }

    activeSlotDialog?.let { slot ->
        var editNote by remember(slot.id) { mutableStateOf(slot.quickNote) }
        AlertDialog(
            onDismissRequest = { activeSlotDialog = null },
            title = { Text(slot.title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(slot.description, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                    OutlinedTextField(
                        value = editNote,
                        onValueChange = { editNote = it },
                        label = { Text("Scratchpad / idea note") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateToolSlot(slot.copy(quickNote = editNote))
                        activeSlotDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.secondaryAccent)
                ) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                Row {
                    IconButton(onClick = {
                        onDeleteToolSlot(slot.id)
                        activeSlotDialog = null
                    }) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete slot",
                            tint = palette.primaryAccent
                        )
                    }
                    TextButton(onClick = { activeSlotDialog = null }) {
                        Text("Close")
                    }
                }
            }
        )
    }
}
