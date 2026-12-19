package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.VoiceCommandAction
import com.example.data.VoiceCommandResult
import com.example.data.VoiceCommandRouter
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkBgBottom
import com.example.ui.theme.WalkBgTop
import com.example.ui.theme.WalkDarkGreenText
import com.example.ui.theme.WalkGoldCoin
import com.example.ui.theme.WalkLimeGreen
import com.example.ui.theme.WalkSubLightGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalVoiceAssistantOverlay(
    visible: Boolean,
    todaySteps: Int,
    stepGoal: Int,
    waterGlasses: Int,
    waterGoal: Int,
    coins: Int,
    onExecuteCommand: (VoiceCommandResult) -> Unit,
    onSpeak: (String) -> Unit,
    onOpenFullAiScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var localeCode by remember { mutableStateOf("te-IN") }
    var partialText by remember { mutableStateOf("") }
    var manualText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Tap Mic & speak in Telugu or English") }
    var lastResult by remember { mutableStateOf<VoiceCommandResult?>(null) }
    var rmsLevel by remember { mutableFloatStateOf(0f) }
    var activeRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var showGuideList by remember { mutableStateOf(false) }

    fun stopListening() {
        runCatching { activeRecognizer?.stopListening() }
        runCatching { activeRecognizer?.destroy() }
        activeRecognizer = null
        isListening = false
        rmsLevel = 0f
    }

    fun handleSpokenText(rawText: String) {
        val clean = rawText.trim()
        if (clean.isBlank()) return
        val result = VoiceCommandRouter.parse(
            rawTranscript = clean,
            todaySteps = todaySteps,
            stepGoal = stepGoal,
            waterGlasses = waterGlasses,
            waterGoal = waterGoal,
            coins = coins
        )
        lastResult = result
        partialText = clean
        statusMessage = result.titleLabel
        onSpeak(result.spokenReply)
        onExecuteCommand(result)

        scope.launch {
            delay(if (result.action is VoiceCommandAction.ReadDailyStatus) 2800L else 1100L)
            if (showDialog && result.action !is VoiceCommandAction.ReadDailyStatus) {
                stopListening()
                showDialog = false
            }
        }
    }

    fun startSpeechCapture() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            statusMessage = "Mic recognizer unavailable here — tap a command chip or type below."
            return
        }
        stopListening()
        lastResult = null
        partialText = ""
        statusMessage = if (localeCode == "te-IN") "వింటున్నాను... మాట్లాడండి" else "Listening... Speak your command"
        isListening = true

        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            activeRecognizer = recognizer
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeCode)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeCode)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    statusMessage = if (localeCode == "te-IN") "వింటున్నాను... (తెలుగు / EN)" else "Listening... Speak now"
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    isListening = false
                    rmsLevel = 0f
                }

                override fun onError(error: Int) {
                    isListening = false
                    rmsLevel = 0f
                    statusMessage = "Couldn't hear clearly. Tap Mic to retry or tap a quick command."
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        partialText = partial
                    }
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    rmsLevel = 0f
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                    if (!spoken.isNullOrBlank()) {
                        handleSpokenText(spoken)
                    } else {
                        statusMessage = "Didn't catch a command. Try again!"
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            recognizer.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            rmsLevel = 0f
            statusMessage = "Could not start mic: ${e.localizedMessage ?: "Try again"}"
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechCapture()
        } else {
            statusMessage = "Allow microphone permission to control the app with your voice."
        }
    }

    fun requestListen() {
        if (isListening) {
            stopListening()
            statusMessage = "Paused. Tap Mic to speak."
        } else if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startSpeechCapture()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopListening() }
    }

    // Floating Mic FAB anchored cleanly above the bottom nav bar
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + scaleIn(tween(240)),
        exit = fadeOut(tween(180)) + scaleOut(tween(180)),
        modifier = modifier
            .navigationBarsPadding()
            .padding(end = 14.dp, bottom = 78.dp)
    ) {
        val pulseTransition = rememberInfiniteTransition(label = "fabPulse")
        val glowAlpha by pulseTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.65f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "fabGlow"
        )
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(68.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            com.example.ui.theme.BtnAiStart.copy(alpha = glowAlpha * 0.8f),
                            com.example.ui.theme.BtnAiEnd.copy(alpha = glowAlpha * 0.45f),
                            Color.Transparent
                        )
                    ),
                    radius = size.minDimension / 2f
                )
            }
            Surface(
                onClick = {
                    showDialog = true
                    lastResult = null
                    partialText = ""
                    manualText = ""
                    showGuideList = false
                    requestListen()
                },
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(2.dp, PureWhite.copy(alpha = 0.85f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .size(56.dp)
                    .shadow(
                        12.dp,
                        CircleShape,
                        ambientColor = com.example.ui.theme.BtnAiEnd,
                        spotColor = com.example.ui.theme.BtnAiStart
                    )
                    .testTag("global_voice_assistant_fab")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    com.example.ui.theme.BtnAiStart,
                                    com.example.ui.theme.BtnAiEnd
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice Assistant",
                        tint = PureWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }

    if (showDialog) {
        LaunchedEffect(showDialog) {
            // Keep screen responsive when dismissed
        }
        Dialog(
            onDismissRequest = {
                stopListening()
                showDialog = false
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable {
                        stopListening()
                        showDialog = false
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = WalkBgTop,
                    border = BorderStroke(1.dp, WalkLimeGreen.copy(alpha = 0.45f)),
                    shadowElevation = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(listOf(WalkBgBottom, WalkBgTop))
                            )
                            .navigationBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top bar: Title + Language toggle + Close
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Voice Assistant",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Text(
                                    text = "వాయిస్ తో యాప్ కంట్రోల్ చేయండి",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = NotoSansTeluguFamily,
                                        color = WalkLimeGreen
                                    )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        localeCode = if (localeCode == "te-IN") "en-IN" else "te-IN"
                                        if (isListening) startSpeechCapture()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = PureWhite.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, WalkLimeGreen.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("voice_lang_toggle_chip")
                                ) {
                                    Text(
                                        text = if (localeCode == "te-IN") "తెలుగు / EN" else "EN / IN",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = NotoSansTeluguFamily
                                        ),
                                        color = WalkLimeGreen,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        stopListening()
                                        showDialog = false
                                    },
                                    modifier = Modifier.testTag("voice_dialog_close_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close voice assistant",
                                        tint = PureWhite
                                    )
                                }
                            }
                        }

                        // Pulsing Voice Orb
                        VoicePulseOrb(
                            isListening = isListening,
                            isSuccess = lastResult != null,
                            rmsLevel = rmsLevel,
                            onClick = { requestListen() }
                        )

                        // Status & Transcript
                        Text(
                            text = if (partialText.isNotBlank()) "\"$partialText\"" else statusMessage,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NotoSansTeluguFamily,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            ),
                            color = PureWhite,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        if (lastResult != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PureWhite,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = WalkBgBottom,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lastResult!!.titleLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = WalkDarkGreenText
                                        )
                                        Text(
                                            text = lastResult!!.spokenReply,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansTeluguFamily),
                                            color = WalkBgBottom
                                        )
                                    }
                                }
                            }
                        }

                        // Manual type/test fallback bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = manualText,
                                onValueChange = { manualText = it },
                                placeholder = {
                                    Text(
                                        "Type command (e.g. start walk, మందులు)",
                                        fontSize = 12.sp,
                                        color = WalkSubLightGreen.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                    focusedBorderColor = WalkLimeGreen,
                                    unfocusedBorderColor = PureWhite.copy(alpha = 0.35f),
                                    cursorColor = WalkLimeGreen,
                                    focusedContainerColor = PureWhite.copy(alpha = 0.08f),
                                    unfocusedContainerColor = PureWhite.copy(alpha = 0.06f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_command_text_input")
                            )
                            Button(
                                onClick = {
                                    if (manualText.isNotBlank()) {
                                        val cmd = manualText
                                        manualText = ""
                                        handleSpokenText(cmd)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = com.example.ui.theme.BtnAiStart,
                                    contentColor = ForestGreenDeep
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("voice_command_send_btn")
                            ) {
                                Text("Run", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Quick Voice Command Chips (tap or speak!)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Try saying / చెప్పి చూడండి:",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = NotoSansTeluguFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = WalkSubLightGreen
                                )
                                TextButton(onClick = { showGuideList = !showGuideList }) {
                                    Text(
                                        text = if (showGuideList) "Hide All" else "All Commands",
                                        color = WalkLimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (!showGuideList) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VoiceCommandRouter.quickVoiceHints.forEach { hint ->
                                        val accentColor = when (hint.category) {
                                            "Walk" -> com.example.ui.theme.BtnWalkStart
                                            "Health" -> com.example.ui.theme.BtnHealthStart
                                            "Status" -> com.example.ui.theme.BtnWaterStart
                                            "Plans" -> Color(0xFF60A5FA)
                                            "Rewards" -> com.example.ui.theme.BtnGoldStart
                                            "Safety" -> Color(0xFFA5B4FC)
                                            "SOS" -> AccentSosRed
                                            else -> WalkLimeGreen
                                        }
                                        val fillColor = when (hint.category) {
                                            "Walk" -> com.example.ui.theme.BtnWalkEnd.copy(alpha = 0.18f)
                                            "Health" -> com.example.ui.theme.BtnHealthSolid.copy(alpha = 0.24f)
                                            "Status" -> com.example.ui.theme.BtnWaterSolid.copy(alpha = 0.24f)
                                            "Plans" -> com.example.ui.theme.BtnInsuranceSolid.copy(alpha = 0.26f)
                                            "Rewards" -> com.example.ui.theme.BtnGoldEnd.copy(alpha = 0.24f)
                                            "Safety" -> com.example.ui.theme.BtnSafetySolid.copy(alpha = 0.26f)
                                            "SOS" -> AccentSosRed.copy(alpha = 0.28f)
                                            else -> PureWhite.copy(alpha = 0.12f)
                                        }
                                        Surface(
                                            onClick = { handleSpokenText(hint.spokenSample) },
                                            shape = RoundedCornerShape(14.dp),
                                            color = fillColor,
                                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.72f)),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                            ) {
                                                Text(
                                                    text = hint.spokenSample,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = PureWhite
                                                )
                                                Text(
                                                    text = hint.teluguLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = NotoSansTeluguFamily,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = accentColor
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VoiceCommandRouter.commandDirectory.forEach { (section, examples) ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = PureWhite.copy(alpha = 0.08f),
                                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.15f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = section,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = WalkGoldCoin
                                                )
                                                examples.forEach { line ->
                                                    Text(
                                                        text = "• $line",
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontFamily = NotoSansTeluguFamily
                                                        ),
                                                        color = PureWhite.copy(alpha = 0.92f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Open full Gemini AI Agent Screen
                        Surface(
                            onClick = {
                                stopListening()
                                showDialog = false
                                onOpenFullAiScreen()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, WalkLimeGreen.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_full_gemini_agent_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = WalkLimeGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Open Full Gemini AI Chat",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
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
private fun VoicePulseOrb(
    isListening: Boolean,
    isSuccess: Boolean,
    rmsLevel: Float,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "voiceOrb")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voiceWave"
    )

    Box(
        modifier = Modifier.size(136.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.30f
            val boost = if (isListening) rmsLevel * 18.dp.toPx() else 0f

            if (isListening) {
                drawCircle(
                    color = WalkLimeGreen.copy(alpha = (1f - wave) * 0.45f),
                    radius = baseR + wave * 34.dp.toPx() + boost,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = WalkGoldCoin.copy(alpha = (1f - wave) * 0.25f),
                    radius = baseR + ((wave + 0.5f) % 1f) * 28.dp.toPx(),
                    center = center
                )
            } else {
                drawCircle(
                    color = WalkLimeGreen.copy(alpha = 0.16f),
                    radius = baseR + 12.dp.toPx(),
                    center = center
                )
            }
        }

        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (isListening) WalkLimeGreen else PureWhite,
            shadowElevation = 14.dp,
            border = BorderStroke(3.dp, if (isSuccess) WalkGoldCoin else WalkLimeGreen),
            modifier = Modifier
                .size(84.dp)
                .testTag("voice_dialog_mic_orb")
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isListening -> Icons.Rounded.GraphicEq
                        isSuccess -> Icons.Rounded.CheckCircle
                        else -> Icons.Rounded.Mic
                    },
                    contentDescription = if (isListening) "Stop listening" else "Start listening",
                    tint = ForestGreenDeep,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
    }

    if (isListening) {
        TextButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Rounded.Stop,
                contentDescription = null,
                tint = WalkLimeGreen,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Tap to Stop", color = WalkLimeGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
