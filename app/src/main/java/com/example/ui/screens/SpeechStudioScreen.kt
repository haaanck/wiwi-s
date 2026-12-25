package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.ui.theme.BlushPill
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LinenCard
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.MossGreen
import com.example.ui.theme.MossGreenDeep
import com.example.ui.theme.MossGreenSoft
import com.example.ui.theme.PetalPink
import com.example.ui.theme.PetalPinkDeep
import com.example.ui.theme.PetalPinkSoft
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SkyMistDeep
import com.example.ui.theme.SkyMistSoft
import com.example.ui.theme.WarmIconBorder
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
    onDownloadPack: (SpeechLanguage) -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onStartOrStopListening: () -> Unit,
    onApplyAlternative: (String) -> Unit,
    onDraftTitleChange: (String) -> Unit,
    onDraftTextChange: (String) -> Unit,
    onPolishDraft: () -> Unit,
    onClearDraft: () -> Unit,
    onSaveTranscript: () -> Unit,
    onAttachAudio: (Uri) -> Unit,
    onDetachAudio: () -> Unit,
    onToggleAudioPlayback: (String) -> Unit,
    onClearError: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterLanguageChange: (SpeechLanguage?) -> Unit,
    onLoadTranscript: (TranscriptEntity) -> Unit,
    onDeleteTranscript: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPacksSheet by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartOrStopListening()
        } else {
            onShowMessage("Microphone permission is needed for offline speech-to-text.")
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAttachAudio(uri)
        }
    }

    val currentPack = speechState.packStatuses[speechState.selectedLanguage] ?: OfflinePackState.Checking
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
                    containerColor = LinenCard.copy(alpha = 0.92f),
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
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Speech Studio",
                                style = MaterialTheme.typography.headlineMedium,
                                color = EspressoInk
                            )
                            Text(
                                text = "English • Français • الدارجة المغربية",
                                style = MaterialTheme.typography.bodySmall,
                                color = CocoaMuted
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
                                contentDescription = "Offline language packs & accuracy settings",
                                tint = EspressoInk
                            )
                        }
                    }
                }
            }

            // Language selector + offline pack status
            item {
                FrostedFolderCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpeechLanguage.entries.forEach { lang ->
                            val selected = lang == speechState.selectedLanguage
                            val pack = speechState.packStatuses[lang]
                            val dotColor = when (pack) {
                                is OfflinePackState.Installed -> MossGreenDeep
                                is OfflinePackState.Downloadable, OfflinePackState.PendingDownload -> MarigoldDeep
                                else -> CocoaMuted
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) PetalPinkSoft else BlushPill,
                                border = BorderStroke(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) PetalPinkDeep else WarmIconBorder.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(62.dp)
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
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                        Text(
                                            text = lang.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) PetalPinkDeep else EspressoInk,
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
                                        color = CocoaMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Honest offline pack status strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when (currentPack) {
                            is OfflinePackState.Installed -> MossGreenSoft
                            is OfflinePackState.Downloadable, OfflinePackState.PendingDownload -> MarigoldSoft
                            else -> SkyMistSoft
                        },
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
                                imageVector = when (currentPack) {
                                    is OfflinePackState.Installed -> Icons.Filled.CheckCircle
                                    is OfflinePackState.Downloadable -> Icons.Filled.Download
                                    else -> Icons.Filled.Info
                                },
                                contentDescription = null,
                                tint = when (currentPack) {
                                    is OfflinePackState.Installed -> MossGreenDeep
                                    is OfflinePackState.Downloadable, OfflinePackState.PendingDownload -> MarigoldDeep
                                    else -> SkyMistDeep
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (currentPack) {
                                    is OfflinePackState.Checking -> "Checking offline pack for ${speechState.selectedLanguage.label}…"
                                    is OfflinePackState.Installed ->
                                        if (currentPack.isFallback)
                                            "Offline ready using ${currentPack.activeLocale} fallback"
                                        else "Offline pack ready (${currentPack.activeLocale})"
                                    is OfflinePackState.Downloadable ->
                                        "Tap to download ${currentPack.targetLocale} offline pack"
                                    is OfflinePackState.PendingDownload ->
                                        "Offline pack download in progress…"
                                    is OfflinePackState.Unavailable -> currentPack.reason
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = EspressoInk,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Manage",
                                style = MaterialTheme.typography.labelSmall,
                                color = EspressoInk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Blooming Record / Stop Orb + live waveform
            item {
                FrostedFolderCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = LinenCard.copy(alpha = 0.9f),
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
                            // Animated blooming petal ring reacting to voice volume
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val baseRadius = size.minDimension * 0.34f
                                val pulseRadius = baseRadius + animatedRms * size.minDimension * 0.14f
                                if (speechState.isListening) {
                                    for (i in 0 until 6) {
                                        rotate(degrees = i * 60f, pivot = center) {
                                            drawCircle(
                                                color = when (i % 3) {
                                                    0 -> PetalPink.copy(alpha = 0.38f)
                                                    1 -> MossGreen.copy(alpha = 0.28f)
                                                    else -> SkyMist.copy(alpha = 0.32f)
                                                },
                                                radius = pulseRadius * 0.62f,
                                                center = Offset(center.x, center.y - pulseRadius * 0.42f)
                                            )
                                        }
                                    }
                                } else {
                                    drawCircle(
                                        color = PetalPinkSoft,
                                        radius = size.minDimension * 0.44f,
                                        center = center
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (speechState.isListening) EspressoInk else PetalPinkDeep,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clickable {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted || speechState.isListening) {
                                            onStartOrStopListening()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                    .testTag("speech_record_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (speechState.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                        contentDescription = if (speechState.isListening) "Stop dictation" else "Start offline dictation",
                                        tint = Color.White,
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
                            color = if (speechState.isListening) PetalPinkDeep else CocoaMuted,
                            fontWeight = if (speechState.isListening) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )

                        AnimatedVisibility(visible = speechState.partialText.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PetalPinkSoft,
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
                                        color = EspressoInk,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = speechState.errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MarigoldSoft,
                                border = BorderStroke(1.dp, Marigold.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = speechState.errorMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EspressoInk,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = onClearError) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Dismiss alert",
                                            modifier = Modifier.size(18.dp),
                                            tint = EspressoInk
                                        )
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
                                    else "Tap the mic above to dictate, or type to edit…"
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

                    // Alternative recognition hypotheses for better accuracy
                    AnimatedVisibility(visible = speechState.alternatives.isNotEmpty()) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(
                                text = "Did you mean? (tap to swap last phrase)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CocoaMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                speechState.alternatives.take(4).forEach { alt ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SkyMistSoft,
                                        border = BorderStroke(1.dp, SkyMistDeep.copy(alpha = 0.28f)),
                                        modifier = Modifier
                                            .clickable { onApplyAlternative(alt) }
                                            .testTag("speech_alt_chip")
                                    ) {
                                        Text(
                                            text = alt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EspressoInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Attached audio memo playback strip
                    AnimatedVisibility(visible = speechState.attachedAudioUri != null) {
                        val uriStr = speechState.attachedAudioUri.orEmpty()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SkyMistSoft,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { onToggleAudioPlayback(uriStr) },
                                    modifier = Modifier.testTag("audio_play_toggle_btn")
                                ) {
                                    Icon(
                                        imageVector = if (speechState.isPlayingAudio) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = if (speechState.isPlayingAudio) "Stop audio" else "Play audio memo",
                                        tint = SkyMistDeep
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = speechState.attachedAudioName ?: "Attached audio",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EspressoInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Play while dictating or keep attached",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CocoaMuted
                                    )
                                }
                                IconButton(onClick = onDetachAudio) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove audio attachment",
                                        tint = CocoaMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action row
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSaveTranscript,
                            colors = ButtonDefaults.buttonColors(containerColor = MossGreenDeep),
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
                            onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("attach_audio_btn")
                        ) {
                            Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Audio")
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
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy text", tint = EspressoInk)
                        }
                        IconButton(
                            onClick = {
                                if (speechState.draftText.isNotBlank()) {
                                    shareText(context, speechState.draftTitle, speechState.draftText)
                                }
                            },
                            modifier = Modifier.testTag("share_transcript_btn")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share text", tint = EspressoInk)
                        }
                        if (speechState.draftText.isNotBlank() || speechState.draftTitle.isNotBlank()) {
                            TextButton(onClick = onClearDraft) {
                                Text("Clear", color = PetalPinkDeep)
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
                        color = EspressoInk
                    )
                    EspressoSearchPill(
                        query = speechState.searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = "Filter saved transcripts…"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = speechState.languageFilter == null,
                            onClick = { onFilterLanguageChange(null) },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BlushPill,
                                selectedLabelColor = EspressoInk
                            )
                        )
                        SpeechLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = speechState.languageFilter == lang,
                                onClick = {
                                    onFilterLanguageChange(
                                        if (speechState.languageFilter == lang) null else lang
                                    )
                                },
                                label = { Text(lang.shortBadge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PetalPinkSoft,
                                    selectedLabelColor = PetalPinkDeep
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
                                color = EspressoInk
                            )
                            Text(
                                text = "Speak in English, French, or Moroccan Darija and save your notes completely offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CocoaMuted,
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
                                color = EspressoInk,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                            IconButton(
                                onClick = {
                                    copyToClipboard(context, item.text)
                                    onShowMessage("Copied")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy saved note",
                                    tint = CocoaMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteTranscript(item.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete saved note",
                                    tint = PetalPinkDeep,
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
                                color = CocoaMuted,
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
                            color = CocoaMuted.copy(alpha = 0.8f)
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
            containerColor = LinenCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                        text = "Offline Language Packs",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EspressoInk
                    )
                    IconButton(onClick = onRefreshPacks) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Recheck packs", tint = EspressoInk)
                    }
                }

                Text(
                    text = "For the most accurate offline dictation, download English, French, and Arabic on your device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CocoaMuted
                )

                SpeechLanguage.entries.forEach { lang ->
                    val status = speechState.packStatuses[lang] ?: OfflinePackState.Checking
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = BlushPill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lang.label} (${lang.nativeLabel})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EspressoInk
                                )
                                Text(
                                    text = when (status) {
                                        is OfflinePackState.Checking -> "Checking…"
                                        is OfflinePackState.Installed ->
                                            "Ready offline • ${status.activeLocale}"
                                        is OfflinePackState.Downloadable ->
                                            "Available to download (${status.targetLocale})"
                                        is OfflinePackState.PendingDownload -> "Downloading…"
                                        is OfflinePackState.Unavailable -> status.reason
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CocoaMuted
                                )
                            }
                            if (status is OfflinePackState.Downloadable || status is OfflinePackState.Unavailable) {
                                OutlinedButton(
                                    onClick = { onDownloadPack(lang) },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Get")
                                }
                            } else if (status is OfflinePackState.Installed) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Installed offline",
                                    tint = MossGreenDeep
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = WarmIconBorder.copy(alpha = 0.2f))

                Text(
                    text = "Moroccan Darija Arabic Variant",
                    style = MaterialTheme.typography.titleSmall,
                    color = EspressoInk
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ar-MA" to "Morocco", "ar-DZ" to "Algeria", "ar-TN" to "Tunisia", "ar-SA" to "Standard AR")
                        .forEach { (code, name) ->
                            FilterChip(
                                selected = preferences.arabicVariantOverride == code,
                                onClick = { onSetArabicVariant(code) },
                                label = { Text("$name ($code)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MossGreenSoft,
                                    selectedLabelColor = MossGreenDeep
                                )
                            )
                        }
                }

                SettingSwitchRow(
                    title = "Prefer offline recognizer",
                    subtitle = "Forces on-device speech engine whenever available",
                    checked = preferences.preferOfflineSpeech,
                    onCheckedChange = onTogglePreferOffline
                )
                SettingSwitchRow(
                    title = "Lock selected language",
                    subtitle = "Prevents Darija/French from auto-switching to English",
                    checked = preferences.lockLanguageStrictly,
                    onCheckedChange = onToggleLockLanguage
                )
                SettingSwitchRow(
                    title = "Smart punctuation cleanup",
                    subtitle = "Formats English/French capitals & Arabic ، ؟ locally",
                    checked = preferences.smartPunctuation,
                    onCheckedChange = onToggleSmartPunctuation
                )

                OutlinedButton(
                    onClick = onOpenVoiceSettings,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Open Android Voice Input Settings")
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = EspressoInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CocoaMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MossGreenDeep)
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
