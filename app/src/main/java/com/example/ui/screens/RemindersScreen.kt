package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ReminderEntity
import com.example.reminders.ReminderScheduler
import com.example.ui.components.FrostedFolderCard
import com.example.ui.theme.BlushPill
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LinenCard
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    state: PetalKitMainState,
    onUpdateWaterReminder: (Boolean, Int) -> Unit,
    onAddCustomReminder: (String, String, Int, Int, Boolean, String) -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onSendTestReminder: () -> Unit,
    onToggleMiniBubbles: (Boolean) -> Unit,
    onAddToolSlotRequested: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSendTestReminder()
        } else {
            onShowMessage("Allow notifications to receive gentle offline chimes.")
        }
    }

    val ensureNotifThen: (() -> Unit) -> Unit = { action ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.canPostNotifications(context)
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MarigoldSoft.copy(alpha = 0.88f),
                    contentPadding = 16.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(LinenCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = MarigoldDeep,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gentle Chimes",
                                style = MaterialTheme.typography.headlineMedium,
                                color = EspressoInk
                            )
                            Text(
                                text = "Offline local reminders • no internet needed",
                                style = MaterialTheme.typography.bodySmall,
                                color = CocoaMuted
                            )
                        }
                    }
                }
            }

            // Repeating Water Reminder Card
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SkyMistSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = SkyMistDeep)
                            }
                            Column {
                                Text("Water Sip Chime", style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                                Text(
                                    text = "Every ${PetalKitViewModel.formatInterval(state.preferences.waterReminderIntervalMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CocoaMuted
                                )
                            }
                        }
                        Switch(
                            checked = state.preferences.waterReminderEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    ensureNotifThen {
                                        onUpdateWaterReminder(true, state.preferences.waterReminderIntervalMinutes)
                                    }
                                } else {
                                    onUpdateWaterReminder(false, state.preferences.waterReminderIntervalMinutes)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = SkyMistDeep),
                            modifier = Modifier.testTag("water_reminder_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(30, 60, 90, 120, 180).forEach { mins ->
                            FilterChip(
                                selected = state.preferences.waterReminderIntervalMinutes == mins,
                                onClick = {
                                    onUpdateWaterReminder(state.preferences.waterReminderEnabled, mins)
                                },
                                label = { Text(PetalKitViewModel.formatInterval(mins)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyMistSoft,
                                    selectedLabelColor = SkyMistDeep
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { ensureNotifThen(onSendTestReminder) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("send_test_reminder_btn")
                    ) {
                        Text("Send a test reminder now")
                    }
                }
            }

            // Custom Toolkit Reminders
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Custom Reminders (${state.reminders.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = EspressoInk
                    )
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MarigoldDeep),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_reminder_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
                    }
                }
            }

            if (state.reminders.isEmpty()) {
                item {
                    FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Text(
                            text = "No custom chimes yet. Schedule daily reminders for voice journals, tea breaks, or errands.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CocoaMuted
                        )
                    }
                }
            } else {
                items(state.reminders, key = { it.id }) { reminder ->
                    val (bg, tint) = when (reminder.category) {
                        "water" -> SkyMistSoft to SkyMistDeep
                        "voice" -> PetalPinkSoft to PetalPinkDeep
                        else -> MossGreenSoft to MossGreenDeep
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = LinenCard.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, WarmIconBorder.copy(alpha = 0.2f)),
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
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = tint)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reminder.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EspressoInk
                                )
                                Text(
                                    text = "${PetalKitViewModel.formatTime(reminder.hour, reminder.minute)} • " +
                                        if (reminder.isDaily) "Daily" else "Once",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CocoaMuted
                                )
                                if (reminder.note.isNotBlank()) {
                                    Text(
                                        text = reminder.note,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CocoaMuted
                                    )
                                }
                            }
                            Switch(
                                checked = reminder.isEnabled,
                                onCheckedChange = { onToggleReminder(reminder) },
                                colors = SwitchDefaults.colors(checkedTrackColor = tint)
                            )
                            IconButton(onClick = { onDeleteReminder(reminder) }) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete reminder",
                                    tint = PetalPinkDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Toolkit Preferences (Mini Bubbles & Modularity)
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text(
                        text = "Toolkit Settings",
                        style = MaterialTheme.typography.titleLarge,
                        color = EspressoInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PetalPinkSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.BubbleChart, contentDescription = null, tint = PetalPinkDeep)
                            }
                            Column {
                                Text("Floating 3D Bubble", style = MaterialTheme.typography.titleSmall, color = EspressoInk)
                                Text(
                                    "Stays visible outside wiwi's over other apps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CocoaMuted
                                )
                            }
                        }
                        Switch(
                            checked = state.preferences.showMiniBubbles,
                            onCheckedChange = onToggleMiniBubbles,
                            colors = SwitchDefaults.colors(checkedTrackColor = PetalPinkDeep),
                            modifier = Modifier.testTag("settings_bubbles_switch")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onAddToolSlotRequested,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reserve a new toolkit slot")
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var hour by remember { mutableIntStateOf(9) }
        var minute by remember { mutableIntStateOf(0) }
        var daily by remember { mutableStateOf(true) }
        var category by remember { mutableStateOf("toolkit") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New offline reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title (e.g. Tea break)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Short note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TimeStepper(
                            label = "Hour",
                            value = hour.toString().padStart(2, '0'),
                            onDec = { hour = (hour + 23) % 24 },
                            onInc = { hour = (hour + 1) % 24 }
                        )
                        Text(":", style = MaterialTheme.typography.headlineMedium, color = EspressoInk)
                        TimeStepper(
                            label = "Min",
                            value = minute.toString().padStart(2, '0'),
                            onDec = { minute = (minute + 55) % 60 },
                            onInc = { minute = (minute + 5) % 60 }
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Repeat daily", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = daily, onCheckedChange = { daily = it })
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("toolkit" to "Toolkit", "water" to "Water", "voice" to "Voice").forEach { (key, lbl) ->
                            FilterChip(
                                selected = category == key,
                                onClick = { category = key },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            ensureNotifThen {
                                onAddCustomReminder(title, note, hour, minute, daily, category)
                            }
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MarigoldDeep)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TimeStepper(
    label: String,
    value: String,
    onDec: () -> Unit,
    onInc: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = CocoaMuted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDec) {
                Icon(Icons.Filled.Remove, contentDescription = "Decrease $label")
            }
            Surface(shape = RoundedCornerShape(12.dp), color = BlushPill) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = EspressoInk,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            IconButton(onClick = onInc) {
                Icon(Icons.Filled.Add, contentDescription = "Increase $label")
            }
        }
    }
}
