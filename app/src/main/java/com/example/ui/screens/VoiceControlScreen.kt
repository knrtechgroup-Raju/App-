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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AiAgentAction
import com.example.data.AiAgentStatus
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.example.data.VoiceCommandResult
import com.example.data.VoiceCommandRouter
import com.example.data.WalkSurakshaUiState
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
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
    onSosClick: () -> Unit,
    onSetFeedback: (messageId: String, vote: Int) -> Unit = { _, _ -> },
    onVoiceCommand: (VoiceCommandResult) -> Unit = {}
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
    var showPlusSheet by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showDisclaimerDialog by remember { mutableStateOf(false) }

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
                        val parsed = VoiceCommandRouter.parse(
                            rawTranscript = spoken,
                            todaySteps = uiState.todaySteps,
                            stepGoal = uiState.stepGoal,
                            waterGlasses = uiState.waterGlasses,
                            waterGoal = uiState.waterGoal,
                            coins = uiState.coins
                        )
                        if (parsed.isNavigationOrInstant) {
                            onSpeakMessage(parsed.spokenReply)
                            scope.launch {
                                snackbarHostState.showSnackbar("Voice: ${parsed.titleLabel}")
                            }
                            onVoiceCommand(parsed)
                        } else {
                            onSendPrompt(spoken)
                        }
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

    // Auto scroll when new live chat messages arrive (skip scrolling on starter initial load so Hero + Cards stay visible!)
    LaunchedEffect(agentState.messages.size, agentState.streamingText) {
        val hasLiveMessages = agentState.messages.any {
            it.id != "starter_user_steps" && it.id != "starter_gemini_reply"
        }
        if (hasLiveMessages || isBusy || agentState.status is AiAgentStatus.Error) {
            // 2 header items (Hero + Feature Cards) + message items + optional streaming/error
            val totalItems = 2 + agentState.messages.size +
                if (isBusy || agentState.status is AiAgentStatus.Error) 1 else 0
            if (totalItems > 0) {
                listState.animateScrollToItem(totalItems - 1)
            }
        }
    }

    fun submitDraft() {
        val clean = draftInput.trim()
        if (clean.isNotBlank() && !isBusy) {
            draftInput = ""
            keyboardController?.hide()
            val parsed = VoiceCommandRouter.parse(
                rawTranscript = clean,
                todaySteps = uiState.todaySteps,
                stepGoal = uiState.stepGoal,
                waterGlasses = uiState.waterGlasses,
                waterGoal = uiState.waterGoal,
                coins = uiState.coins
            )
            if (parsed.isNavigationOrInstant) {
                onSpeakMessage(parsed.spokenReply)
                scope.launch {
                    snackbarHostState.showSnackbar("Voice: ${parsed.titleLabel}")
                }
                onVoiceCommand(parsed)
            } else {
                onSendPrompt(clean)
            }
        }
    }

    fun triggerTopicPrompt(prompt: String) {
        if (!isBusy) {
            keyboardController?.hide()
            onSendPrompt(prompt)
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
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AiAgentV2TopHeader(
                voiceOutputEnabled = agentState.voiceOutputEnabled,
                onBack = onBack,
                onBellClick = { showAlertsDialog = true },
                onClearChat = onClearChat,
                onToggleVoiceOutput = onToggleVoiceOutput,
                onShowDisclaimer = { showDisclaimerDialog = true }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    AiAgentV2QuickPillsRow(
                        isBusy = isBusy,
                        onPlanMyWalk = {
                            triggerTopicPrompt(
                                "Nenu ee roju na remaining steps complete cheyadaniki 15-minute evening walking plan ivvu (Telugu + English mix)"
                            )
                        },
                        onHealthyDiet = {
                            triggerTopicPrompt(
                                "Ee roju evening & dinner ki healthy South Indian diet & water tips cheppu (Telugu + English mix)"
                            )
                        },
                        onInsuranceHelp = {
                            triggerTopicPrompt(
                                "WalkSuraksha Care health & family insurance plans gurinchi explain cheyyi (OPD, hospital & ₹299/mo benefits)"
                            )
                        }
                    )

                    AiAgentV2InputBar(
                        draftInput = draftInput,
                        onDraftChange = { draftInput = it },
                        isListening = isListening,
                        isBusy = isBusy,
                        onPlusClick = { showPlusSheet = true },
                        onMicClick = {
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
                        onSendClick = { submitDraft() }
                    )
                }

                AiAgentV2BottomNavBar(
                    onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                    onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                    onAiAgentClick = {
                        scope.launch {
                            listState.animateScrollToItem(0)
                        }
                    },
                    onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                    onProfileClick = { onNavigate(AppDestination.Account) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "v2_hero_orb") {
                    AiAgentV2HeroOrbSection()
                }

                item(key = "v2_feature_cards") {
                    AiAgentV2FeatureCardsRow(
                        onWalkingCoachClick = {
                            triggerTopicPrompt(
                                "Nenu ee roju ${uiState.todaySteps} steps nadicha, na ${uiState.stepGoal} daily steps goal reach avvadaniki Walking Coach tips ivvu."
                            )
                        },
                        onHealthTipsClick = {
                            triggerTopicPrompt(
                                "Daily healthy diet, water intake, and good sleep kosam simple wellness tips cheppu."
                            )
                        },
                        onInsuranceGuideClick = {
                            triggerTopicPrompt(
                                "WalkSuraksha Care & family health insurance coverage, OPD benefits, and cashless claims gurinchi guide cheyyi."
                            )
                        }
                    )
                }

                items(agentState.messages, key = { it.id }) { msg ->
                    if (msg.isUser) {
                        AiAgentV2UserBubble(
                            message = msg,
                            onCopy = { label, txt -> copyToClipboard(label, txt) }
                        )
                    } else {
                        AiAgentV2AssistantCard(
                            message = msg,
                            liveSteps = uiState.todaySteps,
                            liveGoal = uiState.stepGoal,
                            onCopy = { label, txt -> copyToClipboard(label, txt) },
                            onSpeak = onSpeakMessage,
                            onSetFeedback = { vote -> onSetFeedback(msg.id, vote) },
                            onViewPlanClick = { onNavigate(AppDestination.InsurancePlans) },
                            onActionClick = onExecuteAction
                        )
                    }
                }

                if (agentState.status is AiAgentStatus.Loading || agentState.status is AiAgentStatus.Streaming) {
                    item(key = "v2_streaming_card") {
                        AiAgentV2StreamingCard(
                            streamingText = agentState.streamingText,
                            isLoading = agentState.status is AiAgentStatus.Loading
                        )
                    }
                }

                if (agentState.status is AiAgentStatus.Error) {
                    item(key = "v2_error_card") {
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
                                    contentDescription = "AI Error",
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

                item(key = "v2_bottom_spacer") {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    if (showPlusSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlusSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AiV2Green
                    )
                    Text(
                        text = "Quick Prompts & App Tools",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AiV2GreenDark
                    )
                }

                Text(
                    text = "Tap any topic to ask Gemini AI or jump directly to a WalkSuraksha feature:",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlusSheetOptionChip(
                        label = "Start Walk Tracker",
                        icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        onClick = {
                            showPlusSheet = false
                            onNavigate(AppDestination.LiveGpsTracker)
                        }
                    )
                    PlusSheetOptionChip(
                        label = "Log +1 Water",
                        icon = Icons.Rounded.WaterDrop,
                        onClick = {
                            showPlusSheet = false
                            onExecuteAction(AiAgentAction.ADD_WATER)
                        }
                    )
                    PlusSheetOptionChip(
                        label = "Food Diet Plan",
                        icon = Icons.Rounded.Restaurant,
                        onClick = {
                            showPlusSheet = false
                            onNavigate(AppDestination.FoodDiet)
                        }
                    )
                    PlusSheetOptionChip(
                        label = "Medicine Reminder",
                        icon = Icons.Rounded.Medication,
                        onClick = {
                            showPlusSheet = false
                            onNavigate(AppDestination.MedicationReminder)
                        }
                    )
                    PlusSheetOptionChip(
                        label = "Insurance Plans",
                        icon = Icons.Rounded.VerifiedUser,
                        onClick = {
                            showPlusSheet = false
                            onNavigate(AppDestination.InsurancePlans)
                        }
                    )
                    PlusSheetOptionChip(
                        label = "Family Safety",
                        icon = Icons.Rounded.HealthAndSafety,
                        onClick = {
                            showPlusSheet = false
                            onNavigate(AppDestination.FamilyGroup)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = AiV2Green
                )
            },
            title = {
                Text(
                    text = "WalkSuraksha AI Updates",
                    fontWeight = FontWeight.Bold,
                    color = AiV2GreenDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• Daily Steps: ${uiState.todaySteps} / ${uiState.stepGoal} completed today.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    Text(
                        text = "• Hydration: ${uiState.waterGlasses} / ${uiState.waterGoal} glasses logged.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    Text(
                        text = "• WalkSuraksha Care plan quotes are available starting ₹299/month.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AiV2Green
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAlertsDialog = false
                    onNavigate(AppDestination.InsurancePlans)
                }) {
                    Text("View Plans", color = AiV2Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAlertsDialog = false }) {
                    Text("Close", color = InkSecondary)
                }
            }
        )
    }

    if (showDisclaimerDialog) {
        AlertDialog(
            onDismissRequest = { showDisclaimerDialog = false },
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.HealthAndSafety,
                    contentDescription = null,
                    tint = AiV2Green
                )
            },
            title = {
                Text(
                    text = "General Health Info Only",
                    fontWeight = FontWeight.Bold,
                    color = AiV2GreenDark
                )
            },
            text = {
                Text(
                    text = "WalkSuraksha Gemini AI provides general walking, diet, wellness, and insurance information in Telugu & English. It does not provide medical diagnoses or prescriptions. Please consult a qualified doctor for medical advice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = { showDisclaimerDialog = false }) {
                    Text("Got It", color = AiV2Green, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun AiAgentV2StreamingCard(
    streamingText: String,
    isLoading: Boolean
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, AiV2CardBorder),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GeminiRobotLeafAvatar(size = 30.dp, showOnlineDot = true)
                Text(
                    text = "Gemini AI",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = AiV2GreenDark
                )
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = AiV2Green
                )
                Text(
                    text = if (isLoading) "Thinking..." else "Replying...",
                    style = MaterialTheme.typography.labelSmall,
                    color = AiV2Green
                )
            }
            if (streamingText.isNotBlank()) {
                Text(
                    text = streamingText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansTeluguFamily,
                        fontSize = 14.sp
                    ),
                    color = InkPrimary
                )
            }
        }
    }
}

@Composable
private fun PlusSheetOptionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = AiV2GreenSoft,
        border = BorderStroke(1.dp, AiV2GreenBorder),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AiV2Green,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AiV2GreenDark
            )
        }
    }
}
