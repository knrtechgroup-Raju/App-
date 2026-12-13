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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.DisposableEffect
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
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaOrange
import kotlinx.coroutines.delay
import java.util.Locale

private val SosObsidianTop = Color(0xFF0A0F1A)
private val SosObsidianMid = Color(0xFF0F172A)
private val SosCardSurface = Color(0xFF162033)
private val SosCardBorder = Color(0xFF26354D)
private val SosEmerald = Color(0xFF22C55E)
private val SosEmeraldSoft = Color(0xFF14532D)
private val SosCrimson = Color(0xFFDC2626)
private val SosCrimsonBright = Color(0xFFEF4444)
private val SosAmber = Color(0xFFFBBF24)
private val SosTextPrimary = Color(0xFFF8FAFC)
private val SosTextSecondary = Color(0xFFCBD5E1)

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

    DisposableEffect(Unit) {
        onDispose {
            onEndCallSafe()
        }
    }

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
        if (!state.isCallConnected || visibleTeluguWords >= teluguWords.size) {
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

    val cleanVoiceModeLabel = remember(state.backendRequestStatus, state.isDemoFallbackVoice) {
        when {
            state.backendRequestStatus.contains("Exception", ignoreCase = true) ||
                state.backendRequestStatus.contains("unreachable", ignoreCase = true) ->
                "Voice Backup Ready"
            state.isDemoFallbackVoice -> "Telugu AI Voice Active"
            else -> state.backendRequestStatus.ifBlank { "Live Voice Connected" }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "sarvamSosPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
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
                        colors = listOf(SosObsidianTop, SosObsidianMid, Color(0xFF090E17))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("whatsapp_voice_agent_sos_screen"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
            ) {
                // 1. TOP COMPACT LIVE SOS HEADER
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Pulsing Live SOS Badge
                        Surface(
                            color = SosCrimson.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, SosCrimsonBright.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(SosCrimsonBright)
                                )
                                Text(
                                    text = "LIVE SOS • ${state.locationLabel.substringBefore(",")}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SosTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Call Timer + Voice Mode Pill
                        Surface(
                            color = SosCardSurface,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, SosCardBorder),
                            modifier = Modifier.testTag("voice_agent_backend_status_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (state.isCallConnected) SosEmerald else SosAmber)
                                )
                                Text(
                                    text = callDurationFormatted,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SosTextPrimary
                                )
                            }
                        }
                    }

                    // Horizontal Caller Hero Card (Compact & Crisp)
                    Surface(
                        color = SosCardSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (state.isCallConnected) SosEmerald.copy(alpha = 0.45f) else SosAmber.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Compact Pulsing Voice Avatar
                            Box(
                                modifier = Modifier.size(56.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .scale(pulseScale)
                                        .clip(CircleShape)
                                        .background(
                                            if (state.isCallConnected) SosEmerald.copy(alpha = 0.22f)
                                            else SosAmber.copy(alpha = 0.20f)
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = if (state.isCallConnected) listOf(Color(0xFF15803D), SosEmerald)
                                                else listOf(Color(0xFFD97706), SosAmber)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = "Sarvam AI Voice Agent",
                                        tint = PureWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = state.titleText,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SosTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("voice_agent_title")
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.testTag("voice_agent_live_status_badge")
                                ) {
                                    Icon(
                                        imageVector = if (state.isCallConnected) Icons.Rounded.PhoneInTalk else Icons.Rounded.RingVolume,
                                        contentDescription = null,
                                        tint = if (state.isCallConnected) SosEmerald else SosAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = state.callLiveStatus,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (state.isCallConnected) SosEmerald else SosAmber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("voice_agent_live_status_text")
                                    )
                                }
                                Text(
                                    text = buildString {
                                        if (state.familyPhone.isNotBlank()) {
                                            append("${state.familyName} (${state.familyPhone}) • ")
                                        }
                                        if (state.responseStatus == VoiceAgentResponseStatus.CALLING) {
                                            append("Repeating up to 1 min until response")
                                        } else {
                                            append(cleanVoiceModeLabel)
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SosTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Compact Inline Equalizer Bars
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                val heights = listOf(0.45f, 0.9f, 0.65f, 1.0f, 0.55f)
                                heights.forEachIndexed { idx, factor ->
                                    val dyn = if (idx % 2 == 0) waveBarPhase else (1.25f - waveBarPhase)
                                    val barH = if (state.isCallConnected) {
                                        (8f + 16f * factor * dyn.coerceIn(0.3f, 1f)).dp
                                    } else {
                                        (6f + 6f * dyn).dp
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(3.5.dp)
                                            .height(barH)
                                            .clip(RoundedCornerShape(50))
                                            .background(if (state.isCallConnected) SosEmerald else SosAmber)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. SCROLLABLE MIDDLE CONTENT (Transcript, Response Banner & Live Location)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedVisibility(visible = state.responseStatus == VoiceAgentResponseStatus.FAMILY_COMING) {
                        Surface(
                            color = SosEmeraldSoft,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, SosEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_agent_family_coming_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = SosEmerald,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "Family is on the way! Stay on call",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                        modifier = Modifier.testTag("voice_agent_family_coming_text")
                                    )
                                }
                                Text(
                                    text = "Live location shared on WhatsApp with Indu & Family.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SosTextSecondary
                                )
                                OutlinedButton(
                                    onClick = onResendWhatsAppLocation,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SosEmerald),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("voice_agent_resend_whatsapp_button")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, tint = SosEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open WhatsApp Location", color = PureWhite, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = state.responseStatus == VoiceAgentResponseStatus.CALLING_112) {
                        Surface(
                            color = SurakshaOrange.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SurakshaOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_agent_calling_112_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.PhoneInTalk, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(22.dp))
                                Column {
                                    Text(
                                        text = "Connecting 112 Emergency Control Room...",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Stay calm. Share your GPS coordinates if asked.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SosTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Live Bilingual Voice Transcript Card
                    Surface(
                        color = SosCardSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, SosCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_agent_transcript_card")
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
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = SosEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Live AI Voice Transcript",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = SosEmerald
                                    )
                                }

                                Surface(
                                    onClick = onReplayAiVoice,
                                    color = SosEmerald.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("voice_agent_replay_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = "Replay Telugu Voice",
                                            tint = SosEmerald,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Replay",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SosEmerald
                                        )
                                    }
                                }
                            }

                            // Telugu Voice Script (Crisp Noto Sans Telugu)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "తెలుగు వాయిస్ • Telugu",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = NotoSansTeluguFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = SosAmber
                                )
                                Text(
                                    text = state.teluguScriptTranscript,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = NotoSansTeluguFamily,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 24.sp
                                    ),
                                    color = SosTextPrimary,
                                    modifier = Modifier.testTag("voice_agent_telugu_script_text")
                                )
                                Text(
                                    text = "\"$liveTeluguShown\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = 21.sp
                                    ),
                                    color = SosAmber,
                                    modifier = Modifier.testTag("voice_agent_telugu_transcript_text")
                                )
                            }

                            HorizontalDivider(color = SosCardBorder)

                            // English Transcript
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "English Translation",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SosEmerald
                                )
                                Text(
                                    text = "\"${state.aiTranscript}\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                    color = SosTextSecondary,
                                    modifier = Modifier.testTag("voice_agent_transcript_text")
                                )
                            }

                            // Clean Privacy Footnote
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = SosEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Sarvam AI Voice • Encrypted Emergency Alert",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SosTextSecondary
                                )
                            }
                        }
                    }

                    // Compact GPS Location Strip (Tap to view OpenStreetMap)
                    Surface(
                        color = SosCardSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SosCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Live Location",
                                tint = SosEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${state.locationLabel} (${String.format(Locale.US, "%.4f", state.locationLat)}, ${String.format(Locale.US, "%.4f", state.locationLng)})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SosTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tap to open live GPS pin on map",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SosTextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = SosTextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // 3. PINNED BOTTOM ACTION DOCK (Always visible cleanly above Gesture / Navigation Bar)
                Surface(
                    color = SosObsidianTop,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, SosCardBorder),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "QUICK EMERGENCY ACTIONS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SosTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Primary Action: 1 - I am Coming to Help
                        Button(
                            onClick = onFamilyComingToHelp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("voice_agent_btn_coming_help"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SosEmerald,
                                contentColor = PureWhite
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "1 - I am Coming to Help",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Secondary Row: 2 - Call 112 | End Call • I'm Safe
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onCall112,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("voice_agent_btn_call_112"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SosCrimson,
                                    contentColor = PureWhite
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "2 - Call 112",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = onEndCallSafe,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("voice_agent_end_call_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, SosCardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SosCardSurface,
                                    contentColor = PureWhite
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CallEnd,
                                    contentDescription = null,
                                    tint = SosCrimsonBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "I'm Safe",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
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
