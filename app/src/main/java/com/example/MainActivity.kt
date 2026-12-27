package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.data.BubbleTool
import com.example.data.SubScreen
import com.example.overlay.FloatingBubbleController
import com.example.ui.components.CozyBottomNavBar
import com.example.ui.components.CozyNavRail
import com.example.ui.components.FloralWallpaperBackground
import com.example.ui.components.MiniBubblesOverlay
import com.example.ui.screens.AmbientSoundsScreen
import com.example.ui.screens.BoxBreatheScreen
import com.example.ui.screens.ChecklistToolScreen
import com.example.ui.screens.HomeToolkitScreen
import com.example.ui.screens.MoodToolScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SleepTrackerScreen
import com.example.ui.screens.SpeechStudioScreen
import com.example.ui.screens.SplitTipScreen
import com.example.ui.screens.TeaFocusTimerScreen
import com.example.ui.screens.ThemesBubbleScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.screens.WaterTrackerScreen
import com.example.ui.theme.LocalPetalPalette
import com.example.ui.theme.PetalKitTheme
import com.example.viewmodel.PetalKitViewModel

class MainActivity : ComponentActivity() {

    private lateinit var appViewModel: PetalKitViewModel
    private var pendingOverlayStartAfterPermission = false
    private var openAddSlotRequestCount by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as PetalKitApplication
        val factory = PetalKitViewModel.factory(app, app.container.repository)
        appViewModel = ViewModelProvider(this, factory)[PetalKitViewModel::class.java]

        handleBubbleIntent(intent)

        setContent {
            val state by appViewModel.mainState.collectAsStateWithLifecycle()
            PetalKitTheme(themePreset = state.preferences.themePreset) {
                PetalKitApp(
                    viewModel = appViewModel,
                    openAddSlotSignal = openAddSlotRequestCount,
                    onConsumeAddSlotSignal = { openAddSlotRequestCount = 0 },
                    onRequestOverlayPermission = {
                        pendingOverlayStartAfterPermission = true
                        FloatingBubbleController.openOverlayPermissionSettings(this)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleBubbleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        if (pendingOverlayStartAfterPermission) {
            pendingOverlayStartAfterPermission = false
            if (FloatingBubbleController.canDrawOverlays(this)) {
                FloatingBubbleController.start(this)
                appViewModel.setShowMiniBubbles(true)
                appViewModel.showToast("Floating 3D bubble is now active across apps!")
            } else {
                appViewModel.showToast("Overlay permission not enabled — keeping in-app bubble.")
            }
        }
    }

    private fun handleBubbleIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(FloatingBubbleController.EXTRA_OPEN_ADD_SLOT, false)) {
            appViewModel.selectTab(AppTab.HOME)
            openAddSlotRequestCount++
            intent.removeExtra(FloatingBubbleController.EXTRA_OPEN_ADD_SLOT)
            return
        }
        val subName = intent.getStringExtra(FloatingBubbleController.EXTRA_OPEN_SUBSCREEN)
        if (subName != null) {
            val sub = SubScreen.entries.firstOrNull { it.name == subName }
            if (sub != null) {
                appViewModel.openSubScreen(sub)
                return
            }
        }
        val tabName = intent.getStringExtra(FloatingBubbleController.EXTRA_OPEN_TAB) ?: return
        val tab = AppTab.entries.firstOrNull { it.name == tabName } ?: return
        appViewModel.selectTab(tab)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetalKitApp(
    viewModel: PetalKitViewModel,
    openAddSlotSignal: Int,
    onConsumeAddSlotSignal: () -> Unit,
    onRequestOverlayPermission: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPetalPalette.current
    val state by viewModel.mainState.collectAsStateWithLifecycle()
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val ambientState by viewModel.ambientState.collectAsStateWithLifecycle()
    val isOverlayRunning by FloatingBubbleController.isRunning.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showAddToolSlotDialog by remember { mutableStateOf(false) }
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openAddSlotSignal) {
        if (openAddSlotSignal > 0) {
            showAddToolSlotDialog = true
            onConsumeAddSlotSignal()
        }
    }

    LaunchedEffect(state.preferences.showMiniBubbles) {
        if (state.preferences.showMiniBubbles && FloatingBubbleController.canDrawOverlays(context)) {
            FloatingBubbleController.start(context)
        } else if (!state.preferences.showMiniBubbles && isOverlayRunning) {
            FloatingBubbleController.stop(context)
        }
    }

    val toggleFloatingBubble: (Boolean) -> Unit = { enable ->
        if (!enable) {
            FloatingBubbleController.stop(context)
            viewModel.setShowMiniBubbles(false)
            viewModel.showToast("Floating 3D bubble hidden")
        } else if (FloatingBubbleController.canDrawOverlays(context)) {
            val started = FloatingBubbleController.start(context)
            viewModel.setShowMiniBubbles(true)
            viewModel.showToast(
                if (started) "3D bubble floats over all apps now"
                else "Couldn't start overlay bubble on this device"
            )
        } else {
            showOverlayPermissionDialog = true
        }
    }

    // Back from sub-screen closes sub-screen first
    BackHandler(enabled = state.activeSubScreen != null) {
        viewModel.openSubScreen(null)
    }

    // Back from secondary tabs returns to Home Toolkit
    BackHandler(enabled = state.activeSubScreen == null && state.activeTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    // Back collapses expanded mini bubbles first
    BackHandler(enabled = state.bubblesExpanded) {
        viewModel.collapseBubbles()
    }

    LaunchedEffect(state.toastMessage) {
        val message = state.toastMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
            viewModel.consumeToast()
        }
    }

    val routeKey: Any = state.activeSubScreen ?: state.activeTab

    FloralWallpaperBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 720.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                if (useRail) {
                    CozyNavRail(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(
                        targetState = routeKey,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "route_content"
                    ) { key ->
                        when (key) {
                            SubScreen.SLEEP -> SleepTrackerScreen(
                                state = state,
                                onBack = { viewModel.openSubScreen(null) },
                                onStartSleep = viewModel::startSleepNow,
                                onWakeUp = viewModel::finishSleepAndLog,
                                onCancelSleep = viewModel::cancelActiveSleep,
                                onLogManualSleep = viewModel::logManualSleep,
                                onDeleteSleep = viewModel::deleteSleepLog,
                                onSetGoalHours = viewModel::setSleepGoalHours
                            )

                            SubScreen.THEMES -> ThemesBubbleScreen(
                                currentTheme = state.preferences.themePreset,
                                bubbleConfig = state.preferences.bubbleCustomization,
                                isBubbleEnabled = state.preferences.showMiniBubbles,
                                isOverlayRunning = isOverlayRunning,
                                onBack = { viewModel.openSubScreen(null) },
                                onSelectTheme = viewModel::setTheme,
                                onUpdateBubble = viewModel::updateBubbleCustomization,
                                onToggleBubble = toggleFloatingBubble
                            )

                            SubScreen.TIMER -> TeaFocusTimerScreen(
                                ambientState = ambientState,
                                onToggleAmbientPlayPause = viewModel::toggleAmbientPlayPause,
                                onOpenAmbientSounds = { viewModel.openSubScreen(SubScreen.SOUNDS) },
                                onBack = { viewModel.openSubScreen(null) },
                                onTimerFinished = viewModel::notifyTimerFinished
                            )

                            SubScreen.CHECKLIST -> ChecklistToolScreen(
                                items = state.checklistItems,
                                onBack = { viewModel.openSubScreen(null) },
                                onAddItem = viewModel::addChecklistItem,
                                onToggleItem = viewModel::toggleChecklistItem,
                                onDeleteItem = viewModel::deleteChecklistItem,
                                onClearCompleted = viewModel::clearCompletedChecklist
                            )

                            SubScreen.MOOD -> MoodToolScreen(
                                entries = state.moodEntries,
                                onBack = { viewModel.openSubScreen(null) },
                                onSaveMood = viewModel::addMoodEntry,
                                onDeleteMood = viewModel::deleteMoodEntry
                            )

                            SubScreen.BREATHE -> BoxBreatheScreen(
                                ambientState = ambientState,
                                onToggleAmbientPlayPause = viewModel::toggleAmbientPlayPause,
                                onOpenAmbientSounds = { viewModel.openSubScreen(SubScreen.SOUNDS) },
                                onBack = { viewModel.openSubScreen(null) }
                            )

                            SubScreen.SPLIT_CALC -> SplitTipScreen(
                                onBack = { viewModel.openSubScreen(null) }
                            )

                            SubScreen.UNITS -> UnitConverterScreen(
                                onBack = { viewModel.openSubScreen(null) }
                            )

                            SubScreen.SOUNDS -> AmbientSoundsScreen(
                                state = ambientState,
                                onBack = { viewModel.openSubScreen(null) },
                                onTogglePlayPause = viewModel::toggleAmbientPlayPause,
                                onToggleLayer = viewModel::toggleAmbientLayer,
                                onLayerVolumeChange = viewModel::setAmbientLayerVolume,
                                onMasterVolumeChange = viewModel::setAmbientMasterVolume,
                                onApplyPreset = viewModel::applyAmbientPreset,
                                onClearAll = viewModel::clearAmbientLayers,
                                onSetTimerMinutes = viewModel::setAmbientSleepTimerMinutes
                            )

                            AppTab.HOME -> HomeToolkitScreen(
                                state = state,
                                ambientState = ambientState,
                                isOverlayBubbleActive = isOverlayRunning,
                                onOpenTab = viewModel::selectTab,
                                onOpenSubScreen = viewModel::openSubScreen,
                                onQuickSip = { viewModel.logWater(250) },
                                onToggleAmbientPlayPause = viewModel::toggleAmbientPlayPause,
                                onToggleFloatingBubble = {
                                    val currentlyOn = isOverlayRunning ||
                                        (state.preferences.showMiniBubbles && FloatingBubbleController.canDrawOverlays(context))
                                    toggleFloatingBubble(!currentlyOn)
                                },
                                onOpenTranscript = viewModel::loadTranscriptIntoEditor,
                                onAddToolSlotRequested = { showAddToolSlotDialog = true },
                                onUpdateToolSlot = viewModel::updateCustomToolSlot,
                                onDeleteToolSlot = viewModel::deleteCustomToolSlot
                            )

                            AppTab.VOICE -> SpeechStudioScreen(
                                speechState = speechState,
                                preferences = state.preferences,
                                transcripts = state.transcripts,
                                onSelectLanguage = viewModel::selectSpeechLanguage,
                                onSetArabicVariant = viewModel::setArabicVariant,
                                onTogglePreferOffline = viewModel::setPreferOfflineSpeech,
                                onToggleLockLanguage = viewModel::setLockLanguageStrictly,
                                onToggleSmartPunctuation = viewModel::setSmartPunctuation,
                                onRefreshPacks = viewModel::refreshOfflinePacks,
                                onOpenVoiceSettings = viewModel::openVoiceSettings,
                                onBuildSystemVoiceIntent = viewModel::buildSystemVoiceIntent,
                                onSystemVoiceResult = viewModel::handleSystemVoiceResult,
                                onToggleReadAloud = viewModel::toggleReadDraftAloud,
                                onStartOrStopListening = viewModel::startOrStopListening,
                                onApplyAlternative = viewModel::applyAlternative,
                                onDraftTitleChange = viewModel::updateDraftTitle,
                                onDraftTextChange = viewModel::updateDraftText,
                                onPolishDraft = viewModel::polishDraftNow,
                                onConvertArabizi = viewModel::convertDraftArabiziToArabic,
                                onClearDraft = viewModel::clearDraft,
                                onSaveTranscript = viewModel::saveCurrentTranscript,
                                onAttachAudio = viewModel::attachAudioFile,
                                onDetachAudio = viewModel::detachAudioFile,
                                onToggleAudioPlayback = viewModel::toggleAudioPlayback,
                                onSeekAudio = viewModel::seekAudioTo,
                                onSkipAudio = viewModel::skipAudioBy,
                                onSetPlaybackSpeed = viewModel::setPlaybackSpeed,
                                onTranscribeDirect = viewModel::transcribeUploadedAudioDirect,
                                onPlayAndListen = viewModel::playAndListenHandsFree,
                                onClearError = viewModel::clearSpeechError,
                                onSearchChange = viewModel::setSpeechSearchQuery,
                                onFilterLanguageChange = viewModel::setSpeechLanguageFilter,
                                onLoadTranscript = viewModel::loadTranscriptIntoEditor,
                                onDeleteTranscript = viewModel::deleteTranscript,
                                onShowMessage = viewModel::showToast
                            )

                            AppTab.WATER -> WaterTrackerScreen(
                                state = state,
                                onLogWater = viewModel::logWater,
                                onUndoLast = viewModel::undoLastWaterLog,
                                onDeleteLog = viewModel::deleteWaterLog,
                                onSetGoal = viewModel::setDailyWaterGoal
                            )

                            AppTab.REMINDERS -> RemindersScreen(
                                state = state,
                                onUpdateWaterReminder = viewModel::setWaterReminderConfig,
                                onAddCustomReminder = viewModel::addCustomReminder,
                                onToggleReminder = viewModel::toggleReminder,
                                onDeleteReminder = viewModel::deleteReminder,
                                onSendTestReminder = viewModel::sendTestReminder,
                                onToggleMiniBubbles = toggleFloatingBubble,
                                onAddToolSlotRequested = { showAddToolSlotDialog = true },
                                onShowMessage = viewModel::showToast
                            )
                        }
                    }

                    // Bottom nav bar on handheld widths
                    if (!useRail) {
                        CozyBottomNavBar(
                            activeTab = state.activeTab,
                            onSelectTab = viewModel::selectTab,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                    // In-app 3D bubble fallback ONLY when system overlay service is not already showing
                    if (state.preferences.showMiniBubbles && !isOverlayRunning) {
                        MiniBubblesOverlay(
                            customization = state.preferences.bubbleCustomization,
                            expanded = state.bubblesExpanded,
                            todayWaterMl = state.todayWaterTotalMl,
                            goalWaterMl = state.preferences.dailyWaterGoalMl,
                            onToggleExpand = viewModel::toggleBubblesExpanded,
                            onSelectTool = { tool ->
                                when (tool) {
                                    BubbleTool.WATER -> viewModel.logWater(250)
                                    BubbleTool.VOICE -> viewModel.selectTab(AppTab.VOICE)
                                    BubbleTool.SLEEP -> viewModel.openSubScreen(SubScreen.SLEEP)
                                    BubbleTool.REMINDERS -> viewModel.selectTab(AppTab.REMINDERS)
                                    BubbleTool.TIMER -> viewModel.openSubScreen(SubScreen.TIMER)
                                    BubbleTool.CHECKLIST -> viewModel.openSubScreen(SubScreen.CHECKLIST)
                                    BubbleTool.MOOD -> viewModel.openSubScreen(SubScreen.MOOD)
                                    BubbleTool.BREATHE -> viewModel.openSubScreen(SubScreen.BREATHE)
                                    BubbleTool.SPLIT_CALC -> viewModel.openSubScreen(SubScreen.SPLIT_CALC)
                                    BubbleTool.UNITS -> viewModel.openSubScreen(SubScreen.UNITS)
                                    BubbleTool.SOUNDS -> viewModel.openSubScreen(SubScreen.SOUNDS)
                                    BubbleTool.THEMES -> viewModel.openSubScreen(SubScreen.THEMES)
                                    BubbleTool.ADD_SLOT -> showAddToolSlotDialog = true
                                }
                            }
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = if (useRail) 20.dp else 86.dp, start = 16.dp, end = 16.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = palette.ink,
                            contentColor = palette.canvas,
                            shape = RoundedCornerShape(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showOverlayPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showOverlayPermissionDialog = false },
            title = { Text("Enable Floating 3D Bubble", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "To keep your glossy 3D bubble floating even when you leave wiwi's, Android needs \"Display over other apps\" permission for wiwi's.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showOverlayPermissionDialog = false
                        onRequestOverlayPermission()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent)
                ) {
                    Text("Allow Overlay")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayPermissionDialog = false }) {
                    Text("Not now")
                }
            }
        )
    }

    if (showAddToolSlotDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var tint by remember { mutableStateOf("pink") }

        AlertDialog(
            onDismissRequest = { showAddToolSlotDialog = false },
            title = { Text("Add Toolkit Slot", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tool name (e.g. Grocery List)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("What will it do?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Quick scratchpad note (optional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("pink" to "Petal", "green" to "Moss", "blue" to "Sky", "marigold" to "Marigold")
                            .forEach { (key, label) ->
                                FilterChip(
                                    selected = tint == key,
                                    onClick = { tint = key },
                                    label = { Text(label) }
                                )
                            }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            viewModel.addCustomToolSlot(title, desc, tint, note)
                            showAddToolSlotDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.secondaryAccent)
                ) {
                    Text("Add Slot")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddToolSlotDialog = false }) { Text("Cancel") }
            }
        )
    }
}
