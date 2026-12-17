package com.example.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BirthdayCelebrationState
import com.example.data.FallAlertState
import com.example.data.FullScreenEmergencyAlertState
import com.example.data.MissingCheckState
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private val EmergencyCrimson = Color(0xFFB71C1C)
private val EmergencyBrightRed = Color(0xFFE53935)

@Composable
fun FallDetectionCountdownDialog(
    state: FallAlertState,
    onConfirmSafe: () -> Unit,
    onTriggerNow: () -> Unit
) {
    if (!state.isVisible) return

    val isCrash = state.eventType == com.example.data.FallCrashEventType.CRASH
    val titleText = if (isCrash) "Crash / Hard Impact Detected!" else "Sudden Fall Detected!"
    val progressDenominator = state.totalSeconds.coerceAtLeast(1).toFloat()

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = titleText,
                        tint = EmergencyBrightRed,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = "Are You OK?",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = EmergencyCrimson
                    )
                    Text(
                        text = "$titleText • SOS in ${state.secondsRemaining} sec",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaOrange
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(EmergencyBrightRed),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.secondsRemaining}",
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite,
                            modifier = Modifier.testTag("fall_timer_seconds")
                        )
                        Text(
                            text = "sec",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                }
                Text(
                    text = "If no response in ${state.secondsRemaining} sec, WalkSuraksha will auto-send SMS, WhatsApp & Call to your emergency contacts with your live Google Maps location (${state.locationLabel}).",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LinearProgressIndicator(
                    progress = { (state.secondsRemaining / progressDenominator).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = EmergencyBrightRed,
                    trackColor = Color(0xFFFFCDD2)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSafe,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A), contentColor = PureWhite),
                shape = RoundedCornerShape(14.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("fall_nenu_safe_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(22.dp), tint = PureWhite)
                Spacer(modifier = Modifier.width(8.dp))
                Text("I am OK", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
            }
        },
        dismissButton = {
            Button(
                onClick = onTriggerNow,
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyBrightRed, contentColor = PureWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("fall_send_sos_now_button")
            ) {
                Text("Send SOS", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
            }
        }
    )
}

@Composable
fun MissingCheckDialog(
    state: MissingCheckState,
    onConfirmSafe: () -> Unit,
    onTriggerFamilyAlert: () -> Unit
) {
    if (!state.isVisible) return

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = SurakshaOrange)
                Text(
                    text = "Meeru Safe aa?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SurakshaOrange
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${state.inactiveHours} Hours nundi movement detect kaledu. Reply lekapothe ${state.secondsRemaining}s lo mee Family Group ki Alert velthundi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LinearProgressIndicator(
                    progress = { state.secondsRemaining / 15f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SurakshaOrange,
                    trackColor = SurakshaOrangeSoft
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSafe,
                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                modifier = Modifier.testTag("missing_safe_reply_button")
            ) {
                Text("Avunu, Nenu Safe")
            }
        },
        dismissButton = {
            TextButton(onClick = onTriggerFamilyAlert) {
                Text("Alert Family", color = EmergencyCrimson)
            }
        }
    )
}

@Composable
fun FullScreenRedEmergencyAlert(
    state: FullScreenEmergencyAlertState,
    onAcknowledgeAndStopSiren: () -> Unit
) {
    if (!state.isVisible) return
    val context = LocalContext.current

    val flashTransition = rememberInfiniteTransition(label = "sosRedFlash")
    val flashTopColor by flashTransition.animateColor(
        initialValue = Color(0xFFFF1744),
        targetValue = Color(0xFF7F0000),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flashTop"
    )
    val flashBottomColor by flashTransition.animateColor(
        initialValue = Color(0xFFB71C1C),
        targetValue = Color(0xFFFF3D00),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flashBottom"
    )
    val flashBadgeAlpha by flashTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flashBadge"
    )

    val recipients = state.recipientNames.ifEmpty { listOf("Indu", "Sathish") }
    val fullAlertText = remember(state.alertMessage, state.locationLink, state.timeText) {
        "${state.alertMessage}\nLocation (Bhadradri Kothagudem): ${state.locationLink}\nTime: ${state.timeText}"
    }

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
                        listOf(
                            flashTopColor,
                            EmergencyBrightRed,
                            flashBottomColor
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp)
                .testTag("red_flashing_sos_sent_screen")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = PureWhite.copy(alpha = 0.22f * flashBadgeAlpha),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, PureWhite)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = PureWhite)
                        Text(
                            text = if (state.isSirenPlaying) {
                                "SIREN ON • ALERT SENT TO ${recipients.joinToString(" & ").uppercase()}"
                            } else {
                                "EMERGENCY ALERT ACTIVE"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(PureWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "SOS Sent",
                            tint = EmergencyCrimson,
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Text(
                        text = state.headline,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp
                        ),
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("full_screen_red_alert_title")
                    )

                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = state.alertMessage.ifBlank { "Emergency! I need help" },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = EmergencyCrimson,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("sos_sent_message_text")
                            )
                            Text(
                                text = "Sent to: ${recipients.joinToString(" & ")}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SurakshaGreenDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("sos_sent_recipients_text")
                            )
                        }
                    }

                    Surface(
                        color = PureWhite.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        SafetyLocationHelper.openOpenStreetMap(
                                            context = context,
                                            latitude = state.locationLat,
                                            longitude = state.locationLng
                                        )
                                    }
                                    .padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = PureWhite)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Bhadradri Kothagudem Live Location (Tap to open)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite
                                    )
                                    Text(
                                        text = state.locationLink,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = PureWhite.copy(alpha = 0.95f),
                                        modifier = Modifier.testTag("sos_sent_location_link")
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = PureWhite)
                                Text(
                                    text = "Time: ${state.timeText.ifBlank { SafetyLocationHelper.currentFormattedTime() }}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite,
                                    modifier = Modifier.testTag("sos_sent_time_text")
                                )
                            }
                        }
                    }

                    // Recipient delivery badges + Quick WhatsApp Indu / Sathish
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recipients.take(2).forEachIndexed { idx, name ->
                            val phone = state.recipientPhones.getOrNull(idx)
                            Surface(
                                onClick = {
                                    SafetyLocationHelper.launchDirectWhatsApp(
                                        context = context,
                                        message = fullAlertText,
                                        phoneNumber = phone,
                                        chooserTitle = "Alert $name"
                                    )
                                },
                                color = PureWhite.copy(alpha = 0.95f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sos_sent_whatsapp_${name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = SurakshaGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "$name ✓",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = SurakshaGreenDark
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                SafetyLocationHelper.launchDialIntent(context, state.contactPhone.ifBlank { "112" })
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("emergency_call_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = EmergencyCrimson)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call", style = MaterialTheme.typography.titleMedium)
                        }

                        Button(
                            onClick = {
                                SafetyLocationHelper.launchDirectWhatsApp(
                                    context = context,
                                    message = fullAlertText,
                                    phoneNumber = state.recipientPhones.firstOrNull() ?: state.contactPhone,
                                    chooserTitle = "WhatsApp SOS Alert"
                                )
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp)
                                .testTag("emergency_velluthunna_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp Family", style = MaterialTheme.typography.titleSmall)
                        }
                    }

                    Button(
                        onClick = onAcknowledgeAndStopSiren,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("emergency_nenu_chusanu_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "I'm Safe • Stop Siren",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BirthdayCelebrationFullScreen(
    state: BirthdayCelebrationState,
    onClaimCoins: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val infiniteTransition = rememberInfiniteTransition(label = "birthdayAnim")
    val fallProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "confettiFall"
    )
    val balloonBob by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "balloonBob"
    )

    val particles = remember {
        List(38) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat(),
                listOf(SurakshaGreen, SurakshaOrange, Color(0xFFFFD600), Color(0xFFE91E63), Color(0xFF00BCD4))[it % 5]
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF006E35), SurakshaGreen, Color(0xFFFF8F00))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Confetti
                particles.forEachIndexed { idx, (xFrac, phaseOffset, color) ->
                    val y = ((fallProgress + phaseOffset) % 1f) * size.height
                    val x = xFrac * size.width + sin((fallProgress * 6f + idx).toDouble()).toFloat() * 18f
                    rotate(fallProgress * 360f + idx * 14f, pivot = Offset(x, y)) {
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, y),
                            size = Size(14f, 24f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }

                // Floating Balloons
                val balloonColors = listOf(Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF40C4FF), Color(0xFFE040FB))
                balloonColors.forEachIndexed { i, bColor ->
                    val bx = size.width * (0.16f + i * 0.22f)
                    val by = size.height * (0.18f + (if (i % 2 == 0) balloonBob else 1f - balloonBob) * 0.06f)
                    drawLine(
                        color = PureWhite.copy(alpha = 0.7f),
                        start = Offset(bx, by + 38f),
                        end = Offset(bx, by + 110f),
                        strokeWidth = 3f
                    )
                    drawOval(
                        color = bColor,
                        topLeft = Offset(bx - 28f, by - 36f),
                        size = Size(56f, 72f)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Animated Cake Badge
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(SurakshaOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cake,
                                contentDescription = "Birthday Cake",
                                tint = SurakshaOrange,
                                modifier = Modifier.size(54.dp)
                            )
                        }

                        Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "🎂 Happy Birthday! 🎈",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SurakshaGreenDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Text(
                            text = "Happy Birthday ${state.userName}! ${state.bonusCoins} Coins FREE Gift!",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = SurakshaGreenDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("birthday_headline_text")
                        )

                        Text(
                            text = "Meeru arogyamga & surakshamga undalani Walk & Suraksha korukuntundhi!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = onClaimCoins,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("claim_birthday_coins_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.alreadyClaimed) "Claimed! Close" else "Claim 500 Coins FREE",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        TextButton(onClick = onDismiss) {
                            Text("Close", color = SurakshaGreenDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RewardAdWatchDialog(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onCompleted: () -> Unit
) {
    if (!isVisible) return

    var secondsLeft by remember { mutableIntStateOf(5) }
    LaunchedEffect(isVisible) {
        secondsLeft = 5
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = SurakshaOrange)
                Text("Partner Wellness Highlight", color = SurakshaGreenDark)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = SurakshaGreenSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SurakshaGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "TATA AIA Suraksha Tip",
                            style = MaterialTheme.typography.titleSmall,
                            color = SurakshaGreenDark
                        )
                        Text(
                            text = "Walk daily & earn free Gift Vouchers. Protect your family with Rs 1 Crore Term Cover!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (5 - secondsLeft) / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SurakshaOrange,
                    trackColor = SurakshaOrangeSoft
                )
                Text(
                    text = if (secondsLeft > 0) {
                        "Reward unlocks in $secondsLeft sec..."
                    } else {
                        "Ready! Claim your +10 Coins now 🎉"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = SurakshaOrange
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onCompleted,
                enabled = secondsLeft == 0,
                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                modifier = Modifier.testTag("claim_reward_ad_coins_button")
            ) {
                Text("Claim +10 Coins")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
