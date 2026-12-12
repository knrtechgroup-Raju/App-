package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SafetyLocationHelper
import com.example.data.VoiceAgentResponseStatus
import com.example.data.WhatsAppVoiceAgentState
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaOrange
import kotlinx.coroutines.delay
import java.util.Locale

private val WhatsAppDeepBg = Color(0xFF061914)
private val WhatsAppMidBg = Color(0xFF0A3226)
private val WhatsAppEmerald = Color(0xFF25D366)
private val WhatsAppTeal = Color(0xFF128C7E)
private val SosUrgentRed = Color(0xFFE53935)
private val SosUrgentCrimson = Color(0xFFB71C1C)
private val SarvamGold = Color(0xFFFFD54F)

@Composable
fun WhatsAppVoiceAgentSosScreen(
    state: WhatsAppVoiceAgentState,
    onFamilyComingToHelp: () -> Unit,
    onCall112: () -> Unit,
    onResendWhatsAppLocation: () -> Unit,
    onReplayAiVoice: () -> Unit,
    onEndCallSafe: () -> Unit
) {
    if (!state.isVisible) return

    val context = LocalContext.current
    var elapsedSeconds by remember(state.timeText, state.isVisible) { mutableIntStateOf(0) }
    val teluguWords = remember(state.teluguTranscript) { state.teluguTranscript.split(" ") }
    var visibleTeluguWords by remember(state.teluguTranscript, state.isVisible) { mutableIntStateOf(0) }

    LaunchedEffect(state.isVisible, state.timeText) {
        elapsedSeconds = 0
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    LaunchedEffect(state.isVisible, state.teluguTranscript, state.isCallConnected) {
        if (!state.isCallConnected) {
            visibleTeluguWords = 0
        } else {
            visibleTeluguWords = 0
            for (i in 1..teluguWords.size) {
                visibleTeluguWords = i
                delay(115L)
            }
        }
    }

    val liveTeluguShown = remember(teluguWords, visibleTeluguWords, state.isCallConnected) {
        if (!state.isCallConnected) {
            state.teluguTranscript
        } else if (visibleTeluguWords >= teluguWords.size) {
            state.teluguTranscript
        } else {
            teluguWords.take(visibleTeluguWords).joinToString(" ") + " ▍"
        }
    }

    val callDurationFormatted = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    val pulseTransition = rememberInfiniteTransition(label = "sarvamVoiceAgentPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatarPulse"
    )
    val waveBarPhase by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wavePhase"
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(WhatsAppDeepBg, WhatsAppMidBg, Color(0xFF072219))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("whatsapp_voice_agent_sos_screen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    // Top SOS & Bhadradri Kothagudem Live Badge
                    Surface(
                        color = SosUrgentRed.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, SosUrgentRed.copy(alpha = 0.85f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(SosUrgentRed)
                            )
                            Text(
                                text = "SOS LIVE • ${state.locationLabel.uppercase()}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite
                            )
                        }
                    }

                    // Main Sarvam AI Calling Indu in Telugu Title
                    Text(
                        text = state.titleText,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 30.sp
                        ),
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("voice_agent_title")
                    )

                    // Live Call Status Chip: "Call Ringing..." -> "Call Connected - AI Speaking in Telugu"
                    Surface(
                        color = if (state.isCallConnected) {
                            WhatsAppEmerald.copy(alpha = 0.22f)
                        } else {
                            SarvamGold.copy(alpha = 0.20f)
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.2.dp,
                            if (state.isCallConnected) WhatsAppEmerald else SarvamGold
                        ),
                        modifier = Modifier.testTag("voice_agent_live_status_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isCallConnected) {
                                    Icons.Rounded.PhoneInTalk
                                } else {
                                    Icons.Rounded.RingVolume
                                },
                                contentDescription = null,
                                tint = if (state.isCallConnected) WhatsAppEmerald else SarvamGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${state.callLiveStatus}  •  $callDurationFormatted",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (state.isCallConnected) WhatsAppEmerald else SarvamGold,
                                modifier = Modifier.testTag("voice_agent_live_status_text")
                            )
                        }
                    }

                    // Backend /sos-alert Sync & Demo Mode Pill
                    Surface(
                        color = PureWhite.copy(alpha = 0.09f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (state.isDemoFallbackVoice) SarvamGold.copy(alpha = 0.55f) else WhatsAppEmerald.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.testTag("voice_agent_backend_status_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = if (state.isDemoFallbackVoice) SarvamGold else WhatsAppEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = state.backendRequestStatus,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = PureWhite.copy(alpha = 0.92f)
                            )
                        }
                    }

                    // Pulsing Sarvam AI Voice Agent Avatar + Waveform
                    Box(
                        modifier = Modifier.size(96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(
                                    if (state.isCallConnected) WhatsAppEmerald.copy(alpha = 0.24f) else SarvamGold.copy(alpha = 0.20f)
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(WhatsAppTeal, WhatsAppEmerald))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = "Sarvam AI Telugu Voice Agent",
                                tint = PureWhite,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    // Live Audio Waveform Visualizer
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.height(24.dp)
                    ) {
                        val baseHeights = listOf(0.45f, 0.85f, 0.6f, 1.0f, 0.7f, 0.9f, 0.5f, 0.8f, 0.45f)
                        baseHeights.forEachIndexed { idx, factor ->
                            val dynamicFactor = if (idx % 2 == 0) waveBarPhase else (1.25f - waveBarPhase)
                            val barHeight = if (state.isCallConnected) {
                                (8f + 15f * factor * dynamicFactor.coerceIn(0.3f, 1f)).dp
                            } else {
                                (6f + 6f * dynamicFactor).dp
                            }
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(barHeight)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (state.isCallConnected) WhatsAppEmerald else SarvamGold)
                            )
                        }
                    }

                    // Dynamic Status Banner when Family Responds (1 or 2)
                    AnimatedVisibility(visible = state.responseStatus == VoiceAgentResponseStatus.FAMILY_COMING) {
                        Surface(
                            color = WhatsAppEmerald,
                            shape = RoundedCornerShape(18.dp),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_agent_family_coming_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = WhatsAppDeepBg,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = "Family is on the way! Stay on call",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = WhatsAppDeepBg,
                                        modifier = Modifier.testTag("voice_agent_family_coming_text")
                                    )
                                }
                                Text(
                                    text = "Live Bhadradri Kothagudem location shared on WhatsApp with Indu & Family.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = WhatsAppDeepBg.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(
                                    onClick = onResendWhatsAppLocation,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, WhatsAppDeepBg.copy(alpha = 0.65f)),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("voice_agent_resend_whatsapp_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        tint = WhatsAppDeepBg,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Open / Resend WhatsApp Location",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = WhatsAppDeepBg
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = state.responseStatus == VoiceAgentResponseStatus.CALLING_112) {
                        Surface(
                            color = SurakshaOrange,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_agent_calling_112_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneInTalk,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Connecting 112 Emergency Control Room...",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Stay calm. Share Bhadradri Kothagudem GPS location.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }
                    }

                    // Bilingual Telugu + English Live Voice Transcript Card
                    Surface(
                        color = PureWhite.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, WhatsAppEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_agent_transcript_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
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
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = WhatsAppEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "SARVAM AI TRANSCRIPT • TELUGU + ENGLISH",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = WhatsAppEmerald
                                    )
                                }

                                IconButton(
                                    onClick = onReplayAiVoice,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("voice_agent_replay_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "Replay Telugu Voice",
                                        tint = PureWhite
                                    )
                                }
                            }

                            // Highlighted Live Spoken Telugu Transcript
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "తెలుగు వాయిస్ (Telugu Voice)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SarvamGold
                                )
                                Text(
                                    text = state.teluguScriptTranscript,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 22.sp
                                    ),
                                    color = PureWhite,
                                    modifier = Modifier.testTag("voice_agent_telugu_script_text")
                                )
                                Text(
                                    text = "\"$liveTeluguShown\"",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 22.sp
                                    ),
                                    color = SarvamGold,
                                    modifier = Modifier.testTag("voice_agent_telugu_transcript_text")
                                )
                            }

                            HorizontalDivider(color = PureWhite.copy(alpha = 0.16f))

                            // English Transcript Section
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "ENGLISH TRANSCRIPT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = WhatsAppEmerald
                                )
                                Text(
                                    text = "\"${state.aiTranscript}\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = 22.sp
                                    ),
                                    color = PureWhite.copy(alpha = 0.92f),
                                    modifier = Modifier.testTag("voice_agent_transcript_text")
                                )
                            }

                            // Backend-Only Key Security Pill
                            Surface(
                                color = PureWhite.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Security,
                                        contentDescription = null,
                                        tint = WhatsAppEmerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${state.voiceEngineLabel} • API Key Backend Only",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }

                    // Live Bhadradri Kothagudem Location Card
                    Surface(
                        color = PureWhite.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                SafetyLocationHelper.openOpenStreetMap(
                                    context = context,
                                    latitude = state.locationLat,
                                    longitude = state.locationLng
                                )
                            }
                            .testTag("voice_agent_location_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Live Location",
                                tint = WhatsAppEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${state.locationLabel} (${String.format(Locale.US, "%.4f", state.locationLat)}, ${String.format(Locale.US, "%.4f", state.locationLng)})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Text(
                                    text = state.locationLink,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Demo Family Response Buttons + End Call
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "FAMILY RESPONSE DEMO",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PureWhite.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = onFamilyComingToHelp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("voice_agent_btn_coming_help"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurakshaGreen,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "1 - I am Coming to Help",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onCall112,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("voice_agent_btn_call_112"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SosUrgentRed,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "2 - Call 112",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onEndCallSafe,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("voice_agent_end_call_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, PureWhite.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SosUrgentCrimson.copy(alpha = 0.25f),
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "End Call • I'm Safe",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
