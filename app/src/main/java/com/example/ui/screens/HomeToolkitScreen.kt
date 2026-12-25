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
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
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
import com.example.data.AppTab
import com.example.data.CustomToolSlotEntity
import com.example.data.SpeechLanguage
import com.example.data.TranscriptEntity
import com.example.ui.components.FrostedFolderCard
import com.example.ui.components.PastelIconTile
import com.example.ui.components.slotIconColor
import com.example.ui.components.slotTintPair
import com.example.ui.theme.BlushPill
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.MossGreenDeep
import com.example.ui.theme.MossGreenSoft
import com.example.ui.theme.PetalPinkDeep
import com.example.ui.theme.PetalPinkSoft
import com.example.ui.theme.SkyMistDeep
import com.example.ui.theme.SkyMistSoft
import com.example.ui.theme.WarmIconBorder
import com.example.viewmodel.PetalKitMainState
import com.example.viewmodel.PetalKitViewModel

@Composable
fun HomeToolkitScreen(
    state: PetalKitMainState,
    isOverlayBubbleActive: Boolean,
    onOpenTab: (AppTab) -> Unit,
    onQuickSip: () -> Unit,
    onToggleFloatingBubble: () -> Unit,
    onOpenTranscript: (TranscriptEntity) -> Unit,
    onAddToolSlotRequested: () -> Unit,
    onUpdateToolSlot: (CustomToolSlotEntity) -> Unit,
    onDeleteToolSlot: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSlotDialog by remember { mutableStateOf<CustomToolSlotEntity?>(null) }

    val recentTranscripts = remember(state.transcripts) {
        state.transcripts.take(3)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimal cozy header (time, date, and search bar removed as requested)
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
                        color = EspressoInk
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MossGreenSoft.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, MossGreenDeep.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudOff,
                                contentDescription = "Offline mode active",
                                tint = MossGreenDeep,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Offline Ready",
                                style = MaterialTheme.typography.labelMedium,
                                color = MossGreenDeep
                            )
                        }
                    }
                }
            }

            // Clean full-width Core Toolkit folder (Languages folder removed as requested)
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
                            accentColor = PetalPinkDeep,
                            tintBackground = PetalPinkSoft,
                            onClick = { onOpenTab(AppTab.VOICE) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_speech"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.WaterDrop,
                            label = "Water",
                            accentColor = SkyMistDeep,
                            tintBackground = SkyMistSoft,
                            badgeText = "${state.todayWaterLogs.size}",
                            onClick = { onOpenTab(AppTab.WATER) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_water"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.NotificationsActive,
                            label = "Chimes",
                            accentColor = MarigoldDeep,
                            tintBackground = MarigoldSoft,
                            onClick = { onOpenTab(AppTab.REMINDERS) },
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_reminders"
                        )
                        PastelIconTile(
                            icon = Icons.Filled.BubbleChart,
                            label = if (isOverlayBubbleActive || state.preferences.showMiniBubbles) "Bubble On" else "3D Bubble",
                            accentColor = MossGreenDeep,
                            tintBackground = MossGreenSoft,
                            badgeText = if (isOverlayBubbleActive) "3D" else null,
                            onClick = onToggleFloatingBubble,
                            modifier = Modifier.weight(1f),
                            testTag = "home_tile_bubbles"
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
                    containerColor = PetalPinkSoft.copy(alpha = 0.88f),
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
                                color = EspressoInk
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Convert voice to text offline in English, Français & Moroccan Darija.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CocoaMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onOpenTab(AppTab.VOICE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PetalPinkDeep,
                                    contentColor = Color.White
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
                                Text("Open Mic", style = MaterialTheme.typography.labelMedium)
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
                    containerColor = SkyMistSoft.copy(alpha = 0.88f),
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
                                .size(62.dp)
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
                                    color = EspressoInk
                                )
                                Text(
                                    text = "${state.todayWaterTotalMl} / $goal ml",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SkyMistDeep,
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
                                color = SkyMistDeep,
                                trackColor = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = SkyMistDeep,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { onQuickSip() }
                                .testTag("home_quick_sip_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+250",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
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
                                color = EspressoInk
                            )
                            Text(
                                text = "Custom slots saved for tools you'll add next",
                                style = MaterialTheme.typography.bodySmall,
                                color = CocoaMuted
                            )
                        }
                        IconButton(
                            onClick = onAddToolSlotRequested,
                            modifier = Modifier.testTag("toolkit_add_slot_icon_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add new toolkit slot",
                                tint = EspressoInk
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (state.customToolSlots.isEmpty()) {
                        Text(
                            text = "Tap + to reserve a slot for your next tool idea.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CocoaMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.customToolSlots.forEach { slot ->
                                val (_, bg) = slotTintPair(slot.tintKey)
                                val iconTint = slotIconColor(slot.tintKey)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = BlushPill.copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, WarmIconBorder.copy(alpha = 0.25f)),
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
                                                color = EspressoInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = slot.quickNote.ifBlank { slot.description },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CocoaMuted,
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
                        color = EspressoInk,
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
                                color = EspressoInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PetalPinkSoft
                            ) {
                                Text(
                                    text = lang.shortBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PetalPinkDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = CocoaMuted,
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
                                tint = MossGreenDeep,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Offline • ${PetalKitViewModel.formatRelativeTime(item.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CocoaMuted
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
                    Text(slot.description, style = MaterialTheme.typography.bodySmall, color = CocoaMuted)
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
                    colors = ButtonDefaults.buttonColors(containerColor = MossGreenDeep)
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
                            tint = PetalPinkDeep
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
