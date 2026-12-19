package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.safety.VoiceSosGuardService
import com.example.safety.VoiceSosServiceBridge
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private val SosRedBright = Color(0xFFFF3B30)
private val SosRedDeep = Color(0xFF9E1414)
private val SosMintActive = Color(0xFF22C55E)
private val SosCardBgTop = Color(0xFF3E1016)
private val SosCardBgBottom = Color(0xFF1A2929)

@Composable
fun HomeEmergencySosCard(
    onSosClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isVoiceGuardActive by VoiceSosServiceBridge.isRunning.collectAsStateWithLifecycle()
    val voiceStatus by VoiceSosServiceBridge.lastHeardStatus.collectAsStateWithLifecycle()
    var permissionWarning by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micGranted = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (micGranted) {
            permissionWarning = false
            VoiceSosGuardService.start(context)
        } else {
            permissionWarning = true
        }
    }

    val toggleVoiceSos: (Boolean) -> Unit = { enable ->
        if (!enable) {
            permissionWarning = false
            VoiceSosGuardService.stop(context)
        } else {
            val micGranted = VoiceSosGuardService.hasMicPermission(context)
            val needsNotif = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            if (micGranted && !needsNotif) {
                permissionWarning = false
                VoiceSosGuardService.start(context)
            } else {
                val perms = buildList {
                    if (!micGranted) add(Manifest.permission.RECORD_AUDIO)
                    if (needsNotif) add(Manifest.permission.POST_NOTIFICATIONS)
                }.toTypedArray()
                permissionLauncher.launch(perms)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sosPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sosPulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sosPulseAlpha"
    )

    val sosInteraction = remember { MutableInteractionSource() }
    val sosPressed by sosInteraction.collectIsPressedAsState()
    val sosTapScale by animateFloatAsState(
        targetValue = if (sosPressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "sosTapScale"
    )

    val cardBorderColor by animateColorAsState(
        targetValue = if (isVoiceGuardActive) {
            SosMintActive.copy(alpha = 0.65f)
        } else {
            SosRedBright.copy(alpha = 0.58f)
        },
        animationSpec = tween(250),
        label = "sosCardBorder"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, cardBorderColor),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(SosCardBgTop, Color(0xFF28171A), SosCardBgBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Prominent Glowing Red SOS Button + Emergency Siren Description
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(78.dp)
                        .scale(sosTapScale)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = sosInteraction,
                            indication = null,
                            onClick = onSosClick
                        )
                        .testTag("home_sos_button")
                ) {
                    // Pulsing outer halo
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(SosRedBright.copy(alpha = pulseAlpha * 0.55f))
                    )
                    // Core red SOS button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFFF6659), SosRedBright, SosRedDeep)
                                )
                            )
                            .border(2.dp, PureWhite.copy(alpha = 0.82f), CircleShape)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "SOS",
                                color = PureWhite,
                                fontSize = 18.sp,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                lineHeight = 19.sp
                            )
                            Text(
                                text = "🆘",
                                fontSize = 11.sp,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Emergency SOS",
                            color = PureWhite,
                            fontSize = 16.sp,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "అత్యవసర సైరన్ & కుటుంబ సభ్యులకు అలర్ట్",
                        color = Color(0xFFFFC1BA),
                        fontSize = 11.5.sp,
                        fontFamily = NotoSansTeluguFamily,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Tap SOS for loud siren + live location alert to family.",
                        color = PureWhite.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        fontFamily = PoppinsFontFamily,
                        lineHeight = 14.sp
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(PureWhite.copy(alpha = 0.14f))
            )

            // Bottom Row: Hands-Free Background Voice SOS Guard Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isVoiceGuardActive) SosMintActive.copy(alpha = 0.14f)
                        else PureWhite.copy(alpha = 0.06f)
                    )
                    .border(
                        width = 0.9.dp,
                        color = if (isVoiceGuardActive) SosMintActive.copy(alpha = 0.55f)
                        else PureWhite.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { toggleVoiceSos(!isVoiceGuardActive) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("home_voice_sos_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isVoiceGuardActive) SosMintActive.copy(alpha = 0.24f)
                            else SosRedBright.copy(alpha = 0.20f)
                        )
                        .border(
                            1.dp,
                            if (isVoiceGuardActive) SosMintActive.copy(alpha = 0.7f)
                            else Color(0xFFFF8A80).copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Icon(
                        imageVector = if (isVoiceGuardActive) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        contentDescription = "Voice SOS Mic",
                        tint = if (isVoiceGuardActive) Color(0xFF86EFAC) else Color(0xFFFFAB91),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Voice SOS Guard",
                            color = PureWhite,
                            fontSize = 13.5.sp,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isVoiceGuardActive) SosMintActive.copy(alpha = 0.28f)
                            else PureWhite.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (isVoiceGuardActive) "LIVE" else "OFF",
                                color = if (isVoiceGuardActive) Color(0xFF86EFAC) else PureWhite.copy(alpha = 0.72f),
                                fontSize = 9.sp,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "వాయిస్: 'SOS', 'Help', 'సహాయం' • యాప్ మూసి ఉన్నా అలర్ట్",
                        color = if (isVoiceGuardActive) Color(0xFFBDF5CB) else PureWhite.copy(alpha = 0.72f),
                        fontSize = 10.5.sp,
                        fontFamily = NotoSansTeluguFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (permissionWarning) {
                            "Mic permission needed for hands-free Voice SOS"
                        } else {
                            voiceStatus
                        },
                        color = if (permissionWarning) Color(0xFFFFC107) else PureWhite.copy(alpha = 0.62f),
                        fontSize = 10.sp,
                        fontFamily = PoppinsFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                Switch(
                    checked = isVoiceGuardActive,
                    onCheckedChange = toggleVoiceSos,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = SosMintActive,
                        uncheckedThumbColor = PureWhite.copy(alpha = 0.85f),
                        uncheckedTrackColor = PureWhite.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier.testTag("home_voice_sos_switch")
                )
            }

            if (isVoiceGuardActive) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Color(0xFF86EFAC),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Active in background notification — emergency siren & family alert ready.",
                        color = Color(0xFFA7F3D0),
                        fontSize = 10.sp,
                        fontFamily = PoppinsFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
