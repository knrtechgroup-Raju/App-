package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContactEmergency
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AiAgentAction
import com.example.data.AiAgentMessage
import com.example.data.AiAgentStatus
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueBorder
import com.example.ui.theme.RefBlueDark
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefCanvasBg
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceControlScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onNavigate: (AppDestination) -> Unit,
    onSendPrompt: (String) -> Unit,
    onExecuteAction: (AiAgentAction) -> Unit,
    onToggleVoiceOutput: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onSosClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    var draftInput by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var activeRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    val agentState = uiState.aiAgent
    val isBusy = agentState.status is AiAgentStatus.Loading || agentState.status is AiAgentStatus.Streaming

    fun startSpeechCapture() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            scope.launch {
                snackbarHostState.showSnackbar("Voice recognition is not available on this device.")
            }
            return
        }
        runCatching { activeRecognizer?.destroy() }
        isListening = true
        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            activeRecognizer = recognizer
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: android.os.Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }

                override fun onError(error: Int) {
                    isListening = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Mic didn't catch that. Tap Mic or type your question.")
                    }
                }

                override fun onPartialResults(partialResults: android.os.Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        draftInput = partial
                    }
                }

                override fun onResults(results: android.os.Bundle?) {
                    isListening = false
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                    if (!spoken.isNullOrBlank()) {
                        draftInput = ""
                        onSendPrompt(spoken)
                    }
                }

                override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
            })
            recognizer.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            scope.launch {
                snackbarHostState.showSnackbar("Could not start microphone: ${e.localizedMessage ?: "Error"}")
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechCapture()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Microphone permission needed for Telugu/English voice input.")
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeRecognizer?.destroy() }
        }
    }

    LaunchedEffect(agentState.messages.size, agentState.streamingText) {
        val totalItems = agentState.messages.size + if (isBusy || agentState.status is AiAgentStatus.Error) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    fun submitDraft() {
        val clean = draftInput.trim()
        if (clean.isNotBlank() && !isBusy) {
            draftInput = ""
            keyboardController?.hide()
            onSendPrompt(clean)
        }
    }

    fun copyToClipboard(label: String, textToCopy: String) {
        if (textToCopy.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, textToCopy))
        scope.launch {
            snackbarHostState.showSnackbar("$label copied!")
        }
    }

    Scaffold(
        containerColor = RefCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Gemini AI Agent",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "తెలుగు & English Separate • Copy Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("voice_menu_button")) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack, modifier = Modifier.testTag("voice_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = PureWhite
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleVoiceOutput,
                        modifier = Modifier.testTag("gemini_voice_toggle")
                    ) {
                        Icon(
                            imageVector = if (agentState.voiceOutputEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (agentState.voiceOutputEnabled) "Mute AI voice" else "Unmute AI voice",
                            tint = PureWhite
                        )
                    }
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("gemini_clear_chat")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "New conversation",
                            tint = PureWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RefBlue)
            )
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.VoiceControl,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onReportsClick = { onNavigate(AppDestination.Challenges) },
                onFriendsClick = { onNavigate(AppDestination.FamilyGroup) },
                onStoreClick = { onNavigate(AppDestination.Reward) },
                onProClick = { onNavigate(AppDestination.Upgrade) },
                onWalkClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onSosClick = onSosClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RefCanvasBg)
                .padding(innerPadding)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live User Snapshot Strip
            Surface(
                color = PureWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContextBadgePill(
                        label = "${uiState.todaySteps}/${uiState.stepGoal} Steps",
                        bgColor = SurakshaGreenSoft,
                        textColor = SurakshaGreenDark
                    )
                    ContextBadgePill(
                        label = "${uiState.waterGlasses}/${uiState.waterGoal} Water",
                        bgColor = RefBlueSoft,
                        textColor = RefBlueDark
                    )
                    ContextBadgePill(
                        label = "${uiState.coins} Coins",
                        bgColor = Color(0xFFFEF3C7),
                        textColor = Color(0xFF92400E)
                    )
                    val savedContacts = uiState.emergencyContacts.count { it.phone.length >= 10 }
                    ContextBadgePill(
                        label = "$savedContacts/3 SOS",
                        bgColor = AccentSosRedSoft,
                        textColor = AccentSosRed
                    )
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(agentState.messages, key = { it.id }) { msg ->
                    GeminiChatBubble(
                        message = msg,
                        onSpeak = onSpeakMessage,
                        onCopy = { label, textToCopy -> copyToClipboard(label, textToCopy) },
                        onActionClick = onExecuteAction
                    )
                }

                if (agentState.status is AiAgentStatus.Loading || agentState.status is AiAgentStatus.Streaming) {
                    item(key = "streaming_bubble") {
                        GeminiStreamingBubble(
                            streamingText = agentState.streamingText,
                            streamingTeluguText = agentState.streamingTeluguText,
                            streamingEnglishText = agentState.streamingEnglishText
                        )
                    }
                }

                if (agentState.status is AiAgentStatus.Error) {
                    item(key = "error_card") {
                        val lastUserPrompt = agentState.messages.lastOrNull { it.isUser }?.text
                        Surface(
                            color = AccentSosRedSoft,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AccentSosRed.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = AccentSosRed
                                )
                                Text(
                                    text = agentState.status.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!lastUserPrompt.isNullOrBlank()) {
                                    TextButton(onClick = { onSendPrompt(lastUserPrompt) }) {
                                        Text("Retry", color = AccentSosRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Suggestion Prompts Row (Real Open-World Gemini AI + App)
            val suggestionPrompts = listOf(
                "చార్మినార్ చరిత్ర తెలుగులో చెప్పు",
                "వెజిటబుల్ బిర్యానీ తయారీ విధానం చెప్పు",
                "AI అంటే ఏమిటి? సులభంగా చెప్పు",
                "Write a motivational short story",
                "BP & Sugar కంట్రోల్ డైట్ చెప్పు",
                "Today na walk & health summary"
            )
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestionPrompts.forEach { prompt ->
                    AssistChip(
                        onClick = { if (!isBusy) onSendPrompt(prompt) },
                        label = {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = RefBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = PureWhite,
                            labelColor = InkPrimary
                        ),
                        border = BorderStroke(1.dp, RefBlueBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            // Bottom Input Bar (Mic + Text + Send)
            Surface(
                color = PureWhite,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            if (isListening) {
                                runCatching { activeRecognizer?.stopListening() }
                                isListening = false
                            } else if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                startSpeechCapture()
                            } else {
                                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        shape = CircleShape,
                        color = if (isListening) SurakshaOrange else SurakshaGreenSoft,
                        border = BorderStroke(1.dp, if (isListening) SurakshaOrange else SurakshaGreenBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_mic_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isListening) "Stop listening" else "Speak in Telugu or English",
                                tint = if (isListening) PureWhite else SurakshaGreenDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draftInput,
                        onValueChange = { draftInput = it },
                        placeholder = {
                            Text(
                                text = if (isListening) "Listening (Telugu/English)..." else "Ask Gemini AI...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submitDraft() }),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RefBlue,
                            unfocusedBorderColor = RefBlueBorder,
                            focusedContainerColor = RefCanvasBg,
                            unfocusedContainerColor = RefCanvasBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gemini_prompt_input")
                    )

                    Surface(
                        onClick = { submitDraft() },
                        enabled = draftInput.isNotBlank() && !isBusy,
                        shape = CircleShape,
                        color = if (draftInput.isNotBlank() && !isBusy) RefBlue else Color(0xFFE2E8F0),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("gemini_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = RefBlue
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send to Gemini AI",
                                    tint = if (draftInput.isNotBlank()) PureWhite else InkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextBadgePill(
    label: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeminiChatBubble(
    message: AiAgentMessage,
    onSpeak: (String) -> Unit,
    onCopy: (label: String, text: String) -> Unit,
    onActionClick: (AiAgentAction) -> Unit
) {
    if (message.isUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                color = SurakshaGreen,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                shadowElevation = 1.dp,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SelectionContainer(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = NotoSansTeluguFamily,
                                lineHeight = 22.sp
                            ),
                            color = PureWhite,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    IconButton(
                        onClick = { onCopy("Question", message.text) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy question",
                            tint = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    } else {
        val hasSeparateScripts = message.teluguText.isNotBlank() || message.englishText.isNotBlank()
        val copyAllPayload = buildString {
            if (message.teluguText.isNotBlank()) {
                append("తెలుగు:\n").append(message.teluguText)
            }
            if (message.englishText.isNotBlank()) {
                if (isNotEmpty()) append("\n\n")
                append("English:\n").append(message.englishText)
            }
            if (isEmpty()) append(message.text)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                border = BorderStroke(1.dp, RefBlueBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(0.95f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(RefBlue, Color(0xFF7C3AED)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = message.modelLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RefBlueDark
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                onClick = { onCopy("Full reply", copyAllPayload) },
                                color = RefCanvasBg,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, RefBlueBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("copy_all_${message.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy all text",
                                        tint = RefBlueDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (message.teluguText.isNotBlank() && message.englishText.isNotBlank()) "Copy All" else "Copy",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RefBlueDark
                                    )
                                }
                            }
                        }
                    }

                    if (hasSeparateScripts) {
                        if (message.teluguText.isNotBlank()) {
                            ScriptAnswerBox(
                                languageTitle = "తెలుగు (Telugu)",
                                text = message.teluguText,
                                containerColor = SurakshaGreenSoft,
                                borderColor = SurakshaGreenBorder,
                                accentColor = SurakshaGreenDark,
                                copyTag = "copy_telugu_${message.id}",
                                speakTag = "speak_telugu_${message.id}",
                                onCopy = { onCopy("Telugu text", message.teluguText) },
                                onSpeak = { onSpeak(message.teluguText) }
                            )
                        }
                        if (message.englishText.isNotBlank()) {
                            ScriptAnswerBox(
                                languageTitle = "English",
                                text = message.englishText,
                                containerColor = RefBlueSoft,
                                borderColor = RefBlueBorder,
                                accentColor = RefBlueDark,
                                copyTag = "copy_english_${message.id}",
                                speakTag = "speak_english_${message.id}",
                                onCopy = { onCopy("English text", message.englishText) },
                                onSpeak = { onSpeak(message.englishText) }
                            )
                        }
                    } else {
                        SelectionContainer {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = NotoSansTeluguFamily,
                                    lineHeight = 23.sp
                                ),
                                color = InkPrimary
                            )
                        }
                    }

                    if (message.actions.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            message.actions.forEach { action ->
                                val isSos = action == AiAgentAction.TRIGGER_SOS || action == AiAgentAction.OPEN_TS_AP_EMERGENCY
                                Button(
                                    onClick = { onActionClick(action) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSos) AccentSosRed else RefBlueSoft,
                                        contentColor = if (isSos) PureWhite else RefBlueDark
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("ai_action_${action.token.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = actionIcon(action),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = action.buttonLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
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

@Composable
private fun ScriptAnswerBox(
    languageTitle: String,
    text: String,
    containerColor: Color,
    borderColor: Color,
    accentColor: Color,
    copyTag: String,
    speakTag: String,
    onCopy: () -> Unit,
    onSpeak: () -> Unit
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = languageTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansTeluguFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(speakTag)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen $languageTitle",
                            tint = accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Surface(
                        onClick = onCopy,
                        color = PureWhite,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(copyTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy $languageTitle",
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Copy",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accentColor
                            )
                        }
                    }
                }
            }

            SelectionContainer {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansTeluguFamily,
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    ),
                    color = InkPrimary
                )
            }
        }
    }
}

@Composable
private fun GeminiStreamingBubble(
    streamingText: String,
    streamingTeluguText: String,
    streamingEnglishText: String
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
        border = BorderStroke(1.dp, RefBlueBorder),
        modifier = Modifier.fillMaxWidth(0.95f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = RefBlue
                )
                Text(
                    text = if (streamingText.isBlank() && streamingTeluguText.isBlank() && streamingEnglishText.isBlank()) {
                        "Gemini AI thinking..."
                    } else {
                        "Gemini AI typing (తెలుగు + English)..."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = RefBlueDark
                )
            }
            if (streamingTeluguText.isNotBlank()) {
                Surface(
                    color = SurakshaGreenSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SurakshaGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "తెలుగు (Telugu)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NotoSansTeluguFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = SurakshaGreenDark
                        )
                        Text(
                            text = streamingTeluguText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = NotoSansTeluguFamily,
                                fontSize = 15.sp,
                                lineHeight = 24.sp
                            ),
                            color = InkPrimary
                        )
                    }
                }
            }
            if (streamingEnglishText.isNotBlank()) {
                Surface(
                    color = RefBlueSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RefBlueBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "English",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RefBlueDark
                        )
                        Text(
                            text = streamingEnglishText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            ),
                            color = InkPrimary
                        )
                    }
                }
            }
            if (streamingTeluguText.isBlank() && streamingEnglishText.isBlank() && streamingText.isNotBlank()) {
                Text(
                    text = streamingText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansTeluguFamily,
                        lineHeight = 23.sp
                    ),
                    color = InkPrimary
                )
            }
        }
    }
}

private fun actionIcon(action: AiAgentAction): ImageVector = when (action) {
    AiAgentAction.START_WALK -> Icons.AutoMirrored.Rounded.DirectionsRun
    AiAgentAction.TRIGGER_SOS -> Icons.Rounded.Warning
    AiAgentAction.ADD_WATER -> Icons.Rounded.WaterDrop
    AiAgentAction.OPEN_BP_SUGAR -> Icons.Rounded.MonitorHeart
    AiAgentAction.OPEN_TS_AP_EMERGENCY -> Icons.Rounded.Shield
    AiAgentAction.OPEN_EMERGENCY_CONTACTS -> Icons.Rounded.ContactEmergency
    AiAgentAction.OPEN_QUIZ -> Icons.Rounded.EmojiEvents
    AiAgentAction.OPEN_MEDS -> Icons.Rounded.MedicalServices
    AiAgentAction.OPEN_FAMILY -> Icons.Rounded.FamilyRestroom
    AiAgentAction.OPEN_REWARDS -> Icons.Rounded.CardGiftcard
    AiAgentAction.OPEN_TIPS -> Icons.Rounded.Lightbulb
}
