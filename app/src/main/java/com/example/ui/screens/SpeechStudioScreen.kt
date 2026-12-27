package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppPreferences
import com.example.data.OfflinePackState
import com.example.data.SpeechLanguage
import com.example.data.TranscriptEntity
import com.example.ui.components.EspressoSearchPill
import com.example.ui.components.FrostedFolderCard
import com.example.ui.theme.LocalPetalPalette
import com.example.viewmodel.PetalKitViewModel
import com.example.viewmodel.SpeechUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SpeechStudioScreen(
    speechState: SpeechUiState,
    preferences: AppPreferences,
    transcripts: List<TranscriptEntity>,
    onSelectLanguage: (SpeechLanguage) -> Unit,
    onSetArabicVariant: (String) -> Unit,
    onTogglePreferOffline: (Boolean) -> Unit,
    onToggleLockLanguage: (Boolean) -> Unit,
    onToggleSmartPunctuation: (Boolean) -> Unit,
    onRefreshPacks: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onBuildSystemVoiceIntent: () -> Intent,
    onSystemVoiceResult: (List<String>) -> Unit,
    onToggleReadAloud: () -> Unit,
    onStartOrStopListening: () -> Unit,
    onApplyAlternative: (String) -> Unit,
    onDraftTitleChange: (String) -> Unit,
    onDraftTextChange: (String) -> Unit,
    onPolishDraft: () -> Unit,
    onConvertArabizi: () -> Unit,
    onClearDraft: () -> Unit,
    onSaveTranscript: () -> Unit,
    onAttachAudio: (Uri) -> Unit,
    onDetachAudio: () -> Unit,
    onToggleAudioPlayback: (String) -> Unit,
    onSeekAudio: (Long) -> Unit,
    onSkipAudio: (Long) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onTranscribeDirect: () -> Unit,
    onPlayAndListen: () -> Unit,
    onClearError: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterLanguageChange: (SpeechLanguage?) -> Unit,
    onLoadTranscript: (TranscriptEntity) -> Unit,
    onDeleteTranscript: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalPetalPalette.current
    var showPacksSheet by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartOrStopListening()
        } else {
            onShowMessage("Microphone permission is needed for speech-to-text.")
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAttachAudio(uri)
        }
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                .orEmpty()
            if (matches.isNotEmpty()) {
                onSystemVoiceResult(matches)
            }
        }
    }

    val launchDeviceVoiceDialog: () -> Unit = {
        try {
            systemVoiceLauncher.launch(onBuildSystemVoiceIntent())
        } catch (_: Exception) {
            onShowMessage("No built-in voice popup found — opening Voice Settings.")
            onOpenVoiceSettings()
        }
    }

    val currentPack = speechState.packStatuses[speechState.selectedLanguage]
        ?: OfflinePackState.Installed(speechState.selectedLanguage.code, isFallback = false)
    val animatedRms by animateFloatAsState(
        targetValue = if (speechState.isListening) speechState.rmsLevel.coerceAtLeast(0.18f) else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "rms_petal_pulse"
    )

    val filteredSaved = remember(transcripts, speechState.languageFilter, speechState.searchQuery) {
        transcripts.filter { entity ->
            val matchLang = speechState.languageFilter == null ||
                entity.languageCode.equals(speechState.languageFilter.code, ignoreCase = true)
            val q = speechState.searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                entity.title.contains(q, ignoreCase = true) ||
                entity.text.contains(q, ignoreCase = true)
            matchLang && matchQuery
        }
    }

    val ensureMicPermission: (() -> Unit) -> Unit = { action ->
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted || speechState.isListening) {
            action()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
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
            // Illustrated Header
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_voice_blossom_1798224953689)
                } else null

                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = palette.card.copy(alpha = 0.94f),
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_voice_blossom_1798224953689,
                            contentDescription = "Speech Studio illustration",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Speech Studio",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.ink
                            )
                            Text(
                                text = "English • Français • الدارجة المغربية",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                        IconButton(
                            onClick = {
                                onRefreshPacks()
                                showPacksSheet = true
                            },
                            modifier = Modifier.testTag("speech_packs_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Language & accuracy settings",
                                tint = palette.ink
                            )
                        }
                    }
                }
            }

            // Built-in Language Selector (7 languages, no blocking download banner)
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Languages",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.ink
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.secondarySoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.secondaryAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Ready offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.secondaryAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpeechLanguage.entries.forEach { lang ->
                            val selected = lang == speechState.selectedLanguage
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) palette.primarySoft else palette.pill,
                                border = BorderStroke(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) palette.primaryAccent else palette.iconBorder.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .clickable { onSelectLanguage(lang) }
                                    .testTag("lang_chip_${lang.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) palette.primaryAccent else palette.secondaryAccent)
                                        )
                                        Text(
                                            text = lang.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) palette.primaryAccent else palette.ink,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = if (lang == SpeechLanguage.DARIJA) {
                                            preferences.arabicVariantOverride
                                        } else {
                                            lang.nativeLabel
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.inkMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subtle built-in engine info bar
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.pill.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPacksSheet = true }
                            .testTag("speech_pack_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = palette.secondaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (currentPack) {
                                    is OfflinePackState.Installed ->
                                        "${speechState.activeEngineName} • ${currentPack.activeLocale}"
                                    is OfflinePackState.Checking -> "Preparing ${speechState.selectedLanguage.label}…"
                                    is OfflinePackState.Unavailable -> currentPack.reason
                                    else -> "${speechState.activeEngineName} ready"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Options",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Upload & Transcribe Audio File Card
            item {
                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = palette.tertiarySoft.copy(alpha = 0.86f),
                    contentPadding = 16.dp
                ) {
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.card.copy(alpha = 0.9f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AudioFile,
                                    contentDescription = null,
                                    tint = palette.tertiaryAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Upload Audio",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink
                                )
                                Text(
                                    text = "MP3, M4A, WAV, OGG & voice memos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkMuted
                                )
                            }
                        }
                        if (speechState.attachedAudioUri != null) {
                            IconButton(
                                onClick = onDetachAudio,
                                modifier = Modifier.testTag("audio_detach_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove uploaded audio",
                                    tint = palette.inkMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (speechState.attachedAudioUri == null) {
                        Button(
                            onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.tertiaryAccent,
                                contentColor = if (palette.isDark) palette.canvas else Color.White
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("upload_audio_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Choose Audio File to Transcribe")
                        }
                    } else {
                        val uriStr = speechState.attachedAudioUri
                        val durationMs = speechState.attachedAudioDurationMs.coerceAtLeast(0L)
                        val positionMs = speechState.audioPositionMs.coerceIn(0L, durationMs.coerceAtLeast(1L))
                        val metaLine = buildString {
                            if (durationMs > 0L) append(PetalKitViewModel.formatMillis(durationMs))
                            if (speechState.attachedAudioSizeLabel.isNotBlank()) {
                                if (isNotEmpty()) append(" • ")
                                append(speechState.attachedAudioSizeLabel)
                            }
                            if (isEmpty()) append("Ready to play or transcribe")
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.card.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = speechState.attachedAudioName ?: "Uploaded audio",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = metaLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.inkMuted
                                        )
                                    }
                                    TextButton(
                                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                        modifier = Modifier.testTag("audio_replace_btn")
                                    ) {
                                        Text("Replace", color = palette.tertiaryAccent)
                                    }
                                }

                                if (durationMs > 0L) {
                                    Slider(
                                        value = positionMs.toFloat(),
                                        onValueChange = { onSeekAudio(it.toLong()) },
                                        valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = palette.tertiaryAccent,
                                            activeTrackColor = palette.tertiaryAccent,
                                            inactiveTrackColor = palette.pill
                                        ),
                                        modifier = Modifier.testTag("audio_seek_slider")
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = PetalKitViewModel.formatMillis(positionMs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.inkMuted
                                        )
                                        Text(
                                            text = PetalKitViewModel.formatMillis(durationMs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.inkMuted
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Playback controls + speed selector
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onSkipAudio(-5_000L) },
                                            modifier = Modifier.testTag("audio_rewind_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Replay5,
                                                contentDescription = "Back 5 seconds",
                                                tint = palette.ink
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = palette.tertiaryAccent,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clickable { onToggleAudioPlayback(uriStr) }
                                                .testTag("audio_play_toggle_btn")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (speechState.isPlayingAudio) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                    contentDescription = if (speechState.isPlayingAudio) "Pause audio" else "Play audio",
                                                    tint = if (palette.isDark) palette.canvas else Color.White,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onSkipAudio(5_000L) },
                                            modifier = Modifier.testTag("audio_forward_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Forward5,
                                                contentDescription = "Forward 5 seconds",
                                                tint = palette.ink
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(0.75f to "0.75x", 1.0f to "1x", 1.25f to "1.25x").forEach { (spd, lbl) ->
                                            val selected = speechState.playbackSpeed == spd
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (selected) palette.tertiarySoft else palette.pill,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) palette.tertiaryAccent else Color.Transparent
                                                ),
                                                modifier = Modifier
                                                    .clickable { onSetPlaybackSpeed(spd) }
                                                    .testTag("audio_speed_${lbl.replace('.', '_')}")
                                            ) {
                                                Text(
                                                    text = lbl,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) palette.tertiaryAccent else palette.inkMuted,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Direct transcribe & hands-free play+listen actions
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { ensureMicPermission(onTranscribeDirect) },
                                        enabled = !speechState.isTranscribingFile,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.primaryAccent,
                                            contentColor = if (palette.isDark) palette.canvas else Color.White
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.testTag("audio_transcribe_direct_btn")
                                    ) {
                                        if (speechState.isTranscribingFile) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Transcribing…")
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.GraphicEq,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Transcribe Direct")
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { ensureMicPermission(onPlayAndListen) },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.testTag("audio_play_and_listen_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Hearing,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Play & Listen")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Blooming Record / Stop Orb + live waveform
            item {
                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = palette.card.copy(alpha = 0.92f),
                    contentPadding = 18.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(134.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val baseRadius = size.minDimension * 0.34f
                                val pulseRadius = baseRadius + animatedRms * size.minDimension * 0.14f
                                if (speechState.isListening) {
                                    for (i in 0 until 6) {
                                        rotate(degrees = i * 60f, pivot = center) {
                                            drawCircle(
                                                color = when (i % 3) {
                                                    0 -> palette.primaryMain.copy(alpha = 0.40f)
                                                    1 -> palette.secondaryMain.copy(alpha = 0.32f)
                                                    else -> palette.tertiaryMain.copy(alpha = 0.35f)
                                                },
                                                radius = pulseRadius * 0.62f,
                                                center = Offset(center.x, center.y - pulseRadius * 0.42f)
                                            )
                                        }
                                    }
                                } else {
                                    drawCircle(
                                        color = palette.primarySoft,
                                        radius = size.minDimension * 0.44f,
                                        center = center
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (speechState.isListening) palette.ink else palette.primaryAccent,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clickable { ensureMicPermission(onStartOrStopListening) }
                                    .testTag("speech_record_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (speechState.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                        contentDescription = if (speechState.isListening) "Stop dictation" else "Start dictation",
                                        tint = if (palette.isDark) palette.canvas else Color.White,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (speechState.isListening) {
                                "Listening in ${speechState.selectedLanguage.nativeLabel}…"
                            } else {
                                speechState.selectedLanguage.hintText
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (speechState.isListening) palette.primaryAccent else palette.inkMuted,
                            fontWeight = if (speechState.isListening) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { ensureMicPermission(launchDeviceVoiceDialog) },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("launch_device_voice_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Activate Built-In Device Voice")
                        }

                        AnimatedVisibility(visible = speechState.partialText.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.primarySoft,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                CompositionLocalProvider(
                                    LocalLayoutDirection provides if (speechState.selectedLanguage.isRtl) {
                                        LayoutDirection.Rtl
                                    } else LayoutDirection.Ltr
                                ) {
                                    Text(
                                        text = speechState.partialText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.ink,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = speechState.errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.warmSoft,
                                border = BorderStroke(1.dp, palette.warmMain.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                Column(modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 6.dp, end = 4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = speechState.errorMessage.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = onClearError) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Dismiss alert",
                                                modifier = Modifier.size(18.dp),
                                                tint = palette.ink
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            onClearError()
                                            ensureMicPermission(launchDeviceVoiceDialog)
                                        }
                                    ) {
                                        Text("Use Built-In Voice Popup", color = palette.primaryAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live RTL-aware Transcript Editor + Alternatives + Actions
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    OutlinedTextField(
                        value = speechState.draftTitle,
                        onValueChange = onDraftTitleChange,
                        label = { Text("Note title (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transcript_title_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (speechState.selectedLanguage.isRtl) {
                            LayoutDirection.Rtl
                        } else LayoutDirection.Ltr
                    ) {
                        OutlinedTextField(
                            value = speechState.draftText,
                            onValueChange = onDraftTextChange,
                            label = {
                                Text(
                                    if (speechState.selectedLanguage.isRtl) "النص المكتوب (الدارجة)"
                                    else "Transcript (${speechState.selectedLanguage.label})"
                                )
                            },
                            placeholder = {
                                Text(
                                    if (speechState.selectedLanguage.isRtl) "النص غادي يبان هنا…"
                                    else "Tap the mic above, upload audio, or type here…"
                                )
                            },
                            minLines = 4,
                            maxLines = 9,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transcript_text_editor")
                        )
                    }

                    AnimatedVisibility(visible = speechState.alternatives.isNotEmpty()) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(
                                text = "Did you mean? (tap to swap last phrase)",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                speechState.alternatives.take(4).forEach { alt ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = palette.tertiarySoft,
                                        border = BorderStroke(1.dp, palette.tertiaryAccent.copy(alpha = 0.28f)),
                                        modifier = Modifier
                                            .clickable { onApplyAlternative(alt) }
                                            .testTag("speech_alt_chip")
                                    ) {
                                        Text(
                                            text = alt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.ink,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSaveTranscript,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.secondaryAccent,
                                contentColor = if (palette.isDark) palette.canvas else Color.White
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("save_transcript_btn")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (speechState.editingTranscriptId != null) "Update" else "Save")
                        }
                        OutlinedButton(
                            onClick = onPolishDraft,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("polish_transcript_btn")
                        ) {
                            Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Polish")
                        }
                        OutlinedButton(
                            onClick = onConvertArabizi,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("convert_arabizi_btn")
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Arabizi → AR")
                        }
                        IconButton(
                            onClick = onToggleReadAloud,
                            modifier = Modifier.testTag("read_aloud_transcript_btn")
                        ) {
                            Icon(
                                imageVector = if (speechState.isSpeakingAloud) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                contentDescription = if (speechState.isSpeakingAloud) "Stop reading aloud" else "Read note aloud with device voice",
                                tint = if (speechState.isSpeakingAloud) palette.primaryAccent else palette.ink
                            )
                        }
                        IconButton(
                            onClick = {
                                if (speechState.draftText.isNotBlank()) {
                                    copyToClipboard(context, speechState.draftText)
                                    onShowMessage("Copied to clipboard")
                                }
                            },
                            modifier = Modifier.testTag("copy_transcript_btn")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy text", tint = palette.ink)
                        }
                        IconButton(
                            onClick = {
                                if (speechState.draftText.isNotBlank()) {
                                    shareText(context, speechState.draftTitle, speechState.draftText)
                                }
                            },
                            modifier = Modifier.testTag("share_transcript_btn")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share text", tint = palette.ink)
                        }
                        if (speechState.draftText.isNotBlank() || speechState.draftTitle.isNotBlank()) {
                            TextButton(onClick = onClearDraft) {
                                Text("Clear", color = palette.primaryAccent)
                            }
                        }
                    }
                }
            }

            // Saved Transcripts library
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Saved Offline Notes (${transcripts.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink
                    )
                    EspressoSearchPill(
                        query = speechState.searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = "Filter saved transcripts…"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = speechState.languageFilter == null,
                                onClick = { onFilterLanguageChange(null) },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.pill,
                                    selectedLabelColor = palette.ink
                                )
                            )
                        }
                        items(SpeechLanguage.entries, key = { "filter_${it.name}" }) { lang ->
                            FilterChip(
                                selected = speechState.languageFilter == lang,
                                onClick = {
                                    onFilterLanguageChange(
                                        if (speechState.languageFilter == lang) null else lang
                                    )
                                },
                                label = { Text(lang.shortBadge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.primarySoft,
                                    selectedLabelColor = palette.primaryAccent
                                )
                            )
                        }
                    }
                }
            }

            if (filteredSaved.isEmpty()) {
                item {
                    val emptyPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_toolkit_empty_1798224954282)
                    } else null
                    FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AsyncImage(
                                model = R.drawable.img_toolkit_empty_1798224954282,
                                contentDescription = "Empty notes basket",
                                placeholder = emptyPainter,
                                error = emptyPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Your transcript basket is quiet",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink
                            )
                            Text(
                                text = "Speak or upload audio in English, French, or Moroccan Darija and save your notes locally.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredSaved, key = { it.id }) { item ->
                    val lang = SpeechLanguage.fromCode(item.languageCode)
                    FrostedFolderCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLoadTranscript(item) },
                        contentPadding = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                            IconButton(
                                onClick = {
                                    copyToClipboard(context, item.text)
                                    onShowMessage("Copied")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy saved note",
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteTranscript(item.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete saved note",
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = PetalKitViewModel.formatRelativeTime(item.createdAt) +
                                if (item.audioDisplayName != null) " • Audio attached" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkMuted.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }

    if (showPacksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPacksSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.card
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Languages & Accuracy",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.ink
                    )
                    IconButton(onClick = onRefreshPacks) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Recheck speech engine", tint = palette.ink)
                    }
                }

                Text(
                    text = "Configured exclusively for English, French, and Moroccan Darija with offline formatting and Arabizi → Arabic conversion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpeechLanguage.entries.forEach { lang ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.secondarySoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.secondaryAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${lang.shortBadge} • ${lang.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.ink
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.iconBorder.copy(alpha = 0.2f))

                Text(
                    text = "Moroccan Darija Arabic Variant",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ar-MA" to "Morocco", "ar-DZ" to "Algeria", "ar-TN" to "Tunisia", "ar-SA" to "Standard AR")
                        .forEach { (code, name) ->
                            FilterChip(
                                selected = preferences.arabicVariantOverride == code,
                                onClick = { onSetArabicVariant(code) },
                                label = { Text("$name ($code)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.secondarySoft,
                                    selectedLabelColor = palette.secondaryAccent
                                )
                            )
                        }
                }

                SettingSwitchRow(
                    title = "Prefer offline recognizer",
                    subtitle = "Prioritizes on-device engine with zero network calls",
                    checked = preferences.preferOfflineSpeech,
                    onCheckedChange = onTogglePreferOffline
                )
                SettingSwitchRow(
                    title = "Lock selected language",
                    subtitle = "Prevents Darija or French from switching to English",
                    checked = preferences.lockLanguageStrictly,
                    onCheckedChange = onToggleLockLanguage
                )
                SettingSwitchRow(
                    title = "Smart punctuation cleanup",
                    subtitle = "Formats capitals & Arabic ، ؟ locally on-device",
                    checked = preferences.smartPunctuation,
                    onCheckedChange = onToggleSmartPunctuation
                )
                HorizontalDivider(color = palette.iconBorder.copy(alpha = 0.2f))
                Text(
                    text = "Active engine: ${speechState.activeEngineName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkMuted
                )
                OutlinedButton(
                    onClick = onOpenVoiceSettings,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("open_voice_settings_btn")
                ) {
                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Device Voice Settings")
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalPetalPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = palette.secondaryAccent)
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("wiwi's transcript", text))
}

private fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title.ifBlank { "wiwi's Transcript" })
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share transcript"))
}
