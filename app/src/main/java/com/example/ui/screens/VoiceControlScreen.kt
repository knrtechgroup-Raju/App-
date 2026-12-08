package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import com.example.data.SafetyVoiceHelper
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefCanvasBg
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceControlScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onNavigate: (AppDestination) -> Unit,
    onStartWalk: () -> Unit,
    onAddWater: () -> Unit,
    onTriggerSos: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onSosClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val voiceHelper = remember { SafetyVoiceHelper(context) }

    var isListening by remember { mutableStateOf(false) }
    var recognizedText by remember { mutableStateOf("Tap mic and speak command (e.g. 'Start Walk', 'SOS', 'Water', 'Quiz')") }
    var hasAudioPermission by remember { mutableStateOf(SafetyLocationHelper.hasLocationPermission(context)) } // Or check audio

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceHelper.shutdown()
        }
    }

    val processCommand: (String) -> Unit = { rawText ->
        val cmd = rawText.lowercase(Locale.ROOT)
        recognizedText = "\"$rawText\""
        when {
            cmd.contains("walk") || cmd.contains("nadich") || cmd.contains("start") -> {
                voiceHelper.speak("Starting live walking session!")
                onStartWalk()
            }
            cmd.contains("sos") || cmd.contains("danger") || cmd.contains("bachao") || cmd.contains("help") -> {
                voiceHelper.speak("Emergency SOS triggered! Alerting family.")
                onTriggerSos()
            }
            cmd.contains("water") || cmd.contains("neellu") || cmd.contains("drink") -> {
                voiceHelper.speak("Adding water glass!")
                onAddWater()
            }
            cmd.contains("quiz") || cmd.contains("question") -> {
                voiceHelper.speak("Opening daily health quiz.")
                onNavigate(AppDestination.DailyQuiz)
            }
            cmd.contains("family") || cmd.contains("safety") -> {
                voiceHelper.speak("Opening family safety group.")
                onNavigate(AppDestination.FamilyGroup)
            }
            cmd.contains("leaderboard") || cmd.contains("rank") -> {
                voiceHelper.speak("Opening weekly leaderboard.")
                onNavigate(AppDestination.Leaderboard)
            }
            cmd.contains("reward") || cmd.contains("store") || cmd.contains("voucher") -> {
                voiceHelper.speak("Opening voucher store.")
                onNavigate(AppDestination.Reward)
            }
            cmd.contains("tips") || cmd.contains("chitkalu") -> {
                voiceHelper.speak("Opening health tips.")
                onNavigate(AppDestination.HealthTips)
            }
            else -> {
                voiceHelper.speak("Command not recognized. Try saying Start Walk or SOS.")
                scope.launch {
                    snackbarHostState.showSnackbar("Command not recognized: '$rawText'. Try 'Start Walk' or 'SOS'")
                }
            }
        }
    }

    val startListeningSession = {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            scope.launch { snackbarHostState.showSnackbar("Speech recognition not available on this device.") }
        } else {
            isListening = true
            recognizedText = "Listening... Speak now (Telugu / English)"
            voiceHelper.speak("Listening for command")

            try {
                val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN") // Telugu & English support
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: android.os.Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() { isListening = false }
                    override fun onError(error: Int) {
                        isListening = false
                        recognizedText = "Tap mic to try again (Error code $error)"
                    }
                    override fun onResults(results: android.os.Bundle?) {
                        isListening = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull()
                        if (!spoken.isNullOrBlank()) {
                            processCommand(spoken)
                        }
                    }
                    override fun onPartialResults(partialResults: android.os.Bundle?) {}
                    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
                })
                recognizer.startListening(intent)
            } catch (e: Exception) {
                isListening = false
                recognizedText = "Mic error: ${e.message}"
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scalePulse"
    )

    Scaffold(
        containerColor = RefCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Voice Control Assistant",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                        Text(
                            text = "Vani AI • Telugu & English Voice Control",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("voice_menu_button")) {
                        Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = PureWhite)
                    }
                },
                actions = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("voice_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = PureWhite)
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Animated Microphone Button
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(if (isListening) SurakshaOrangeSoft else SurakshaGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            startListeningSession()
                        },
                        shape = CircleShape,
                        color = if (isListening) SurakshaOrange else SurakshaGreen,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(if (isListening) (96.dp * pulseScale) else 96.dp)
                            .testTag("voice_mic_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                contentDescription = "Tap to speak",
                                tint = PureWhite,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                }

                Text(
                    text = if (isListening) "Listening... Speak Now" else "Tap Mic & Speak",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isListening) SurakshaOrange else SurakshaGreenDark
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Recognized Command:",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Text(
                            text = recognizedText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = "Quick Voice Command Examples:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    modifier = Modifier.align(Alignment.Start)
                )

                // Quick Command Chips
                val quickCommands = listOf(
                    Triple("🚶‍♂️ Start Walk", "Start Walk", { processCommand("Start Walk") }),
                    Triple("🚨 SOS Alert", "SOS", { processCommand("SOS") }),
                    Triple("💧 Add Water", "Water", { processCommand("Water") }),
                    Triple("🏆 Daily Quiz", "Quiz", { processCommand("Quiz") }),
                    Triple("👨‍👩‍👧 Family Safety", "Family", { processCommand("Family") }),
                    Triple("📊 Leaderboard", "Leaderboard", { processCommand("Leaderboard") }),
                    Triple("🎁 Store & Rewards", "Store", { processCommand("Store") }),
                    Triple("💡 Health Tips", "Tips", { processCommand("Tips") })
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickCommands.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (label, _, onClick) ->
                                OutlinedButton(
                                    onClick = onClick,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SurakshaGreen.copy(alpha = 0.35f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SurakshaGreenDark),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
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
