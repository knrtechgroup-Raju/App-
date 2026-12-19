package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CarCrash
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonalInjury
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.EmergencyContact
import com.example.data.FallAlertState
import com.example.data.FallCrashDetectionUiState
import com.example.data.FallCrashEventRecord
import com.example.data.FallCrashSensitivity
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefOrange
import com.example.ui.theme.SurfaceMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SosAlertCardBg = Color(0xFFFEF2F2)
private val SosAlertCardBorder = Color(0xFFFECACA)
private val SosBrightRed = Color(0xFFEF4444)
private val SosDarkRed = Color(0xFFDC2626)
private val CrashAmberTint = Color(0xFFF97316)

@Composable
fun FallCrashHeader(
    onBack: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("fall_crash_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = PureWhite
            )
        }

        Text(
            text = "Fall & Crash Detection",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            ),
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("fall_crash_settings_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Sensor Diagnostics and Test Settings",
                tint = PureWhite
            )
        }
    }
}

@Composable
fun ProtectionActiveCard(
    protectionActive: Boolean,
    allSensorsOn: Boolean,
    onToggleProtection: (Boolean) -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "sensorPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val containerBrush = if (protectionActive) {
        Brush.horizontalGradient(listOf(Color(0xFF145C40), Color(0xFF0B3F2C)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF283C33), Color(0xFF1A2922)))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (protectionActive) LimeBright.copy(alpha = 0.35f) else PureWhite.copy(alpha = 0.16f)
        ),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerBrush)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            if (protectionActive) EmeraldProgress.copy(alpha = 0.24f)
                            else PureWhite.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (protectionActive) EmeraldProgress else Color(0xFF64748B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "Protection Shield",
                            tint = PureWhite,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (protectionActive) "Protection Active" else "Protection Paused",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (protectionActive) "We're watching over you" else "Turn ON to monitor falls & crashes",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (allSensorsOn) LimeBright.copy(alpha = pulseAlpha)
                                    else Color(0xFFFBBF24)
                                )
                        )
                        Text(
                            text = when {
                                allSensorsOn -> "All Sensors On"
                                protectionActive -> "Sub-sensors Disabled"
                                else -> "Sensors Standby"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (allSensorsOn) LimeBright else Color(0xFFFDE68A)
                        )
                    }
                }

                Switch(
                    checked = protectionActive,
                    onCheckedChange = onToggleProtection,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = EmeraldProgress,
                        uncheckedThumbColor = PureWhite,
                        uncheckedTrackColor = PureWhite.copy(alpha = 0.25f),
                        uncheckedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.testTag("fall_crash_protection_switch")
                )
            }
        }
    }
}

@Composable
fun FallAndCrashToggleRow(
    fallEnabled: Boolean,
    crashEnabled: Boolean,
    onToggleFall: (Boolean) -> Unit,
    onToggleCrash: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DetectionModeMiniCard(
            title = "Fall Detection",
            subtitle = "Detects sudden falls & hard impacts",
            icon = Icons.Rounded.PersonalInjury,
            iconTint = SosBrightRed,
            iconBg = Color(0xFFFEE2E2),
            showRedDot = true,
            enabled = fallEnabled,
            onToggle = onToggleFall,
            testTag = "fall_detection_toggle",
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )

        DetectionModeMiniCard(
            title = "Crash Detection",
            subtitle = "Detects vehicle accidents automatically",
            icon = Icons.Rounded.CarCrash,
            iconTint = CrashAmberTint,
            iconBg = Color(0xFFFFEDD5),
            showRedDot = false,
            enabled = crashEnabled,
            onToggle = onToggleCrash,
            testTag = "crash_detection_toggle",
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun DetectionModeMiniCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    showRedDot: Boolean,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (showRedDot) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(SosBrightRed)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    ),
                    color = InkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    ),
                    color = InkSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp)
                )

                CompactOnOffPillSwitch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    testTag = testTag
                )
            }
        }
    }
}

@Composable
private fun CompactOnOffPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) EmeraldProgress else Color(0xFF94A3B8),
        label = "pillSwitchTrack"
    )
    Box(
        modifier = Modifier
            .size(width = 50.dp, height = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = trackColor,
            modifier = Modifier.size(width = 48.dp, height = 26.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (checked) Arrangement.SpaceBetween else Arrangement.Start
            ) {
                if (checked) {
                    Text(
                        text = "ON",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PureWhite,
                        modifier = Modifier.padding(start = 3.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(PureWhite)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(PureWhite)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "OFF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
fun SosAutoAlertCard(
    fallAlertState: FallAlertState,
    autoAlertSeconds: Int,
    onPreviewAutoAlert: () -> Unit
) {
    val activeCountdown = fallAlertState.isVisible
    val displaySec = if (activeCountdown) fallAlertState.secondsRemaining else autoAlertSeconds
    val progress = if (activeCountdown) {
        (fallAlertState.secondsRemaining.toFloat() / fallAlertState.totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    } else {
        0.58f
    }

    Surface(
        onClick = onPreviewAutoAlert,
        shape = RoundedCornerShape(18.dp),
        color = SosAlertCardBg,
        border = BorderStroke(1.2.dp, SosAlertCardBorder),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sos_auto_alert_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(listOf(SosBrightRed, SosDarkRed))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "SOS",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                ),
                                color = PureWhite
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(PureWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "SOS Auto Alert Bell",
                                tint = RefOrange,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }

                    Text(
                        text = "SOS Auto Alert",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = InkPrimary
                    )
                }

                Text(
                    text = "If no response in $autoAlertSeconds seconds, alert will be sent to emergency contacts with your live location.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        lineHeight = 16.sp
                    ),
                    color = InkSecondary
                )

                // Horizontal SOS progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFEE2E2))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(listOf(SosBrightRed, Color(0xFFFB7185)))
                            )
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SosBrightRed
                ) {
                    Text(
                        text = "AUTO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(PureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = Color(0xFFFCA5A5),
                            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawArc(
                            color = SosBrightRed,
                            startAngle = -55f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(size.width - 28.dp.toPx(), 3.dp.toPx()),
                            size = Size(25.dp.toPx(), size.height - 6.dp.toPx()),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "$displaySec",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            ),
                            color = SosDarkRed
                        )
                        Text(
                            text = "sec",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = SosDarkRed,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                Text(
                    text = "to send alert",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
fun DetectionSensitivityCard(
    selectedSensitivity: FallCrashSensitivity,
    onSelectSensitivity: (FallCrashSensitivity) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Sensitivity Controls",
                    tint = ForestGreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Detection Sensitivity",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Adjust how quickly falls & crashes are detected",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF3F6F4),
                border = BorderStroke(1.dp, Color(0xFFE2EBE5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FallCrashSensitivity.entries.forEach { level ->
                        val isSelected = level == selectedSensitivity
                        Surface(
                            onClick = { onSelectSensitivity(level) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (isSelected) LimeBright else PureWhite,
                            border = if (isSelected) {
                                BorderStroke(1.dp, EmeraldProgress)
                            } else {
                                BorderStroke(1.dp, Color(0xFFE5ECE7))
                            },
                            shadowElevation = if (isSelected) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sensitivity_pill_${level.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) LimeDeepInk else InkPrimary
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = LimeDeepInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Sensitivity recommendation",
                    tint = InkMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Recommended: Medium for daily wear",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
fun FallCrashLiveLocationCard(
    state: FallCrashDetectionUiState,
    onRefreshLocation: () -> Unit,
    onShareLocation: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "mapPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.48f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "Live Location Pin",
                        tint = EmeraldProgress,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Live Location",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldProgress
                    ) {
                        Text(
                            text = "• LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, Color(0xFFDCE5DF))
                    ) {
                        Text(
                            text = if (state.gpsActive) "ON" else "OFF",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Hyderabad Banjara Hills Map Preview with Green Route, Blue "You" Pulse Dot & Black Pin
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onRefreshLocation)
                    .testTag("fall_crash_live_map")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Base city terrain
                    drawRect(color = Color(0xFFF2F3ED))

                    // Soft park patches (KBR / Banjara Hills greens)
                    val parkPath = Path().apply {
                        moveTo(w * 0.05f, h * 0.10f)
                        lineTo(w * 0.25f, h * 0.08f)
                        lineTo(w * 0.20f, h * 0.34f)
                        lineTo(w * 0.04f, h * 0.30f)
                        close()
                    }
                    drawPath(parkPath, color = Color(0xFFD8F3DC))

                    drawRoundRect(
                        color = Color(0xFFDCFCE7),
                        topLeft = Offset(w * 0.52f, h * 0.42f),
                        size = Size(w * 0.18f, h * 0.28f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Hussain Sagar / Musi canal blue ribbon on right
                    val waterPath = Path().apply {
                        moveTo(w * 0.67f, 0f)
                        cubicTo(
                            w * 0.78f, h * 0.35f,
                            w * 0.90f, h * 0.60f,
                            w * 0.80f, h
                        )
                        lineTo(w * 0.96f, h)
                        cubicTo(
                            w, h * 0.55f,
                            w * 0.86f, h * 0.28f,
                            w * 0.76f, 0f
                        )
                        close()
                    }
                    drawPath(waterPath, color = Color(0xFFBAE6FD))

                    // Street network grid
                    val minorRoadColor = Color(0xFFFFFFFF)
                    for (i in 1..5) {
                        val y = h * (i / 6f)
                        drawLine(
                            color = minorRoadColor,
                            start = Offset(0f, y),
                            end = Offset(w, y - h * 0.06f),
                            strokeWidth = 3.5.dp.toPx()
                        )
                    }
                    for (j in 1..6) {
                        val x = w * (j / 7f)
                        drawLine(
                            color = minorRoadColor,
                            start = Offset(x, 0f),
                            end = Offset(x - w * 0.05f, h),
                            strokeWidth = 3.dp.toPx()
                        )
                    }

                    // Major arterial roads
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(0f, h * 0.58f),
                        end = Offset(w, h * 0.34f),
                        strokeWidth = 6.dp.toPx()
                    )

                    val youPoint = Offset(w * 0.35f, h * 0.90f)
                    val destPoint = Offset(w * 0.52f, h * 0.22f)

                    // Green Route Path from You to Banjara Hills pin
                    val routePath = Path().apply {
                        moveTo(youPoint.x, youPoint.y)
                        lineTo(w * 0.43f, h * 0.56f)
                        lineTo(w * 0.50f, h * 0.42f)
                        lineTo(destPoint.x, destPoint.y)
                        lineTo(w * 0.65f, h * 0.14f)
                    }
                    drawPath(
                        path = routePath,
                        color = PureWhite,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = routePath,
                        color = EmeraldProgress,
                        style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Pulsing Blue Dot ("You")
                    drawCircle(
                        color = Color(0xFF2563EB).copy(alpha = pulseAlpha),
                        radius = 12.dp.toPx() * pulseScale,
                        center = youPoint
                    )
                    drawCircle(
                        color = PureWhite,
                        radius = 9.5.dp.toPx(),
                        center = youPoint
                    )
                    drawCircle(
                        color = Color(0xFF2563EB),
                        radius = 6.8.dp.toPx(),
                        center = youPoint
                    )

                    // Black teardrop/circle Pin at Banjara Hills destination
                    drawCircle(
                        color = Color(0xFF111827),
                        radius = 8.dp.toPx(),
                        center = destPoint
                    )
                    drawCircle(
                        color = PureWhite,
                        radius = 3.dp.toPx(),
                        center = destPoint
                    )
                }

                // "You" label near Blue Dot
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureWhite.copy(alpha = 0.9f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 84.dp, y = 26.dp)
                ) {
                    Text(
                        text = "You",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                // Crisp Location Label Card on Map
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PureWhite,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 4.dp, y = 2.dp)
                ) {
                    Text(
                        text = state.liveLocationLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Map Refresh badge top-right
                Surface(
                    onClick = onRefreshLocation,
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.92f),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh GPS Location",
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = EmeraldProgress,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Your current location",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = "${state.liveLocationLabel} • ${state.lastLocationUpdatedLabel}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onShareLocation,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("fall_crash_share_location_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share Live Location",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }
    }
}

@Composable
fun FallCrashEmergencyContactsCard(
    contacts: List<EmergencyContact>,
    onCallContact: (EmergencyContact) -> Unit,
    onMessageContact: (EmergencyContact) -> Unit,
    onManageContacts: () -> Unit,
    onAddContactClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Emergency Contacts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val maxSlot = maxOf(3, contacts.size)
                    Text(
                        text = "${contacts.size} of $maxSlot added",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = InkSecondary
                    )

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onManageContacts)
                            .padding(horizontal = 6.dp)
                            .testTag("fall_crash_manage_contacts"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Manage",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EmeraldProgress
                        )
                    }
                }
            }

            contacts.forEachIndexed { index, contact ->
                FallCrashContactRow(
                    contact = contact,
                    onCall = { onCallContact(contact) },
                    onMessage = { onMessageContact(contact) }
                )
                if (index < contacts.lastIndex) {
                    HorizontalDivider(color = Color(0xFFEDF2EE))
                }
            }

            // Dashed "+ Add Emergency Contact" Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onAddContactClick)
                    .testTag("fall_crash_add_contact_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = EmeraldProgress.copy(alpha = 0.75f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(ForestGreenSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Contact",
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "Add Emergency Contact",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun FallCrashContactRow(
    contact: EmergencyContact,
    onCall: () -> Unit,
    onMessage: () -> Unit
) {
    val avatarDrawable = when {
        contact.avatarKey.contains("priya", ignoreCase = true) ||
            contact.name.contains("priya", ignoreCase = true) -> R.drawable.img_priya_avatar_1797412124877
        contact.avatarKey.contains("rahul", ignoreCase = true) ||
            contact.name.contains("rahul", ignoreCase = true) -> R.drawable.img_aarav_adult_avatar_1797412450196
        contact.avatarKey.contains("asha", ignoreCase = true) ||
            contact.name.contains("asha", ignoreCase = true) -> R.drawable.img_ananya_avatar_1797412450797
        else -> null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (avatarDrawable != null) {
            Image(
                painter = painterResource(avatarDrawable),
                contentDescription = contact.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
            )
        } else {
            val initials = contact.name
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifBlank { "EC" }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ForestGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenPrimary
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = contact.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(EmeraldProgress)
                )
                Text(
                    text = contact.relation.ifBlank { "Family" },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onCall,
            modifier = Modifier
                .size(48.dp)
                .testTag("fall_contact_call_${contact.slotIndex}")
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFECFCCB)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = "Call ${contact.name}",
                    tint = ForestGreenPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        IconButton(
            onClick = onMessage,
            modifier = Modifier
                .size(48.dp)
                .testTag("fall_contact_msg_${contact.slotIndex}")
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFDCFCE7)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                    contentDescription = "Message ${contact.name}",
                    tint = EmeraldProgress,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun HoldForSosBottomButton(
    onHoldSos3Sec: () -> Unit,
    onShortTapHint: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = holdProgress,
        animationSpec = tween(durationMillis = 80),
        label = "sosHoldProgress"
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 10.dp,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        holdProgress = 0f
                        var completed = false
                        val job = scope.launch {
                            val totalSteps = 30
                            for (step in 1..totalSteps) {
                                delay(100L)
                                holdProgress = step / totalSteps.toFloat()
                            }
                            completed = true
                            onHoldSos3Sec()
                        }
                        tryAwaitRelease()
                        job.cancel()
                        if (!completed) {
                            onShortTapHint()
                        }
                        isHolding = false
                        holdProgress = 0f
                    }
                )
            }
            .testTag("fall_crash_hold_sos_button")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFF87171), SosBrightRed, SosDarkRed)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (animatedProgress > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .align(Alignment.CenterStart)
                        .background(Color(0xFF991B1B).copy(alpha = 0.55f))
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.28f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SOS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = PureWhite
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = if (isHolding) {
                            val sec = ((1f - animatedProgress) * 3f).toInt().coerceIn(1, 3)
                            "Holding for SOS (${sec}s)..."
                        } else {
                            "Hold for SOS"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "Instant Alert",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

private data class SafetyFeatureInfoItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color,
    val iconBg: Color
)

@Composable
fun SideSafetyFeatureInfoCardsSection(
    recentEvents: List<FallCrashEventRecord>,
    savedToFirebase: Boolean
) {
    val features = remember {
        listOf(
            SafetyFeatureInfoItem(
                title = "Automatic SOS Alert",
                description = "Sends alert in 30 seconds if you don't respond",
                icon = Icons.Rounded.VerifiedUser,
                accent = ForestGreenPrimary,
                iconBg = Color(0xFFDCFCE7)
            ),
            SafetyFeatureInfoItem(
                title = "Real-Time Live Location",
                description = "Shares exact Google Maps location with your contacts",
                icon = Icons.Rounded.LocationOn,
                accent = EmeraldProgress,
                iconBg = Color(0xFFECFCCB)
            ),
            SafetyFeatureInfoItem(
                title = "One-Tap Emergency Call",
                description = "Call emergency contacts & 112/108 instantly",
                icon = Icons.Rounded.Call,
                accent = ForestGreenPrimary,
                iconBg = Color(0xFFDCFCE7)
            ),
            SafetyFeatureInfoItem(
                title = "Fall Detected?",
                description = "Sudden fall alert sent to family & emergency services",
                icon = Icons.Rounded.PersonalInjury,
                accent = SosBrightRed,
                iconBg = Color(0xFFFEE2E2)
            ),
            SafetyFeatureInfoItem(
                title = "Crash Detected?",
                description = "Vehicle accident auto alert with live location shared instantly",
                icon = Icons.Rounded.CarCrash,
                accent = CrashAmberTint,
                iconBg = Color(0xFFFFEDD5)
            ),
            SafetyFeatureInfoItem(
                title = "Sensitivity Control",
                description = "Low • Medium • High as per your comfort",
                icon = Icons.Rounded.Tune,
                accent = ForestGreenPrimary,
                iconBg = Color(0xFFECFCCB)
            ),
            SafetyFeatureInfoItem(
                title = "100% Privacy Protected",
                description = "Location shared only during emergency",
                icon = Icons.Rounded.Favorite,
                accent = EmeraldProgress,
                iconBg = Color(0xFFDCFCE7)
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Safety & Sensor Highlights",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (savedToFirebase) Icons.Rounded.CloudDone else Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = LimeBright,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (savedToFirebase) "Firebase Synced" else "24x7 Active",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LimeBright
                    )
                }
            }
        }

        // 6 cards in clean 2-column rows + full-width 100% Privacy card
        features.dropLast(1).chunked(2).forEach { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(item.iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = item.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    lineHeight = 14.5.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }

        val privacyItem = features.last()
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(privacyItem.iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = privacyItem.icon,
                        contentDescription = privacyItem.title,
                        tint = privacyItem.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = privacyItem.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                    Text(
                        text = privacyItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
        }

        if (recentEvents.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fall_crash_recent_events_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Recent Fall & Crash Logs",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                    recentEvents.take(4).forEachIndexed { idx, event ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${event.eventType} • ${event.outcome}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (event.outcome.contains("SOS")) SosDarkRed else ForestGreenPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${event.locationLabel} • ${event.timeLabel}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceMuted
                            ) {
                                Text(
                                    text = event.sensitivity,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = InkPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (idx < recentEvents.take(4).lastIndex) {
                            HorizontalDivider(color = Color(0xFFEDF2EE))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FallCrashBottomNavBar(
    onNavigate: (AppDestination) -> Unit
) {
    val navItems = listOf(
        Triple("Home", Icons.Rounded.Home, AppDestination.WalkAndRun),
        Triple("Activity", Icons.AutoMirrored.Rounded.DirectionsRun, AppDestination.LiveGpsTracker),
        Triple("Rewards", Icons.Rounded.CardGiftcard, AppDestination.Reward),
        Triple("Insurance", Icons.Rounded.Security, AppDestination.InsurancePlans),
        Triple("Profile", Icons.Outlined.Person, AppDestination.Account)
    )
    val inactiveGrey = Color(0xFF6B7280)

    Surface(
        color = PureWhite,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { index, (label, icon, dest) ->
                val isHome = index == 0
                Surface(
                    onClick = { onNavigate(dest) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isHome) LimeBright else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("fall_crash_nav_${label.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isHome) ForestGreenDeep else inactiveGrey,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isHome) FontWeight.ExtraBold else FontWeight.Medium
                            ),
                            color = if (isHome) ForestGreenDeep else inactiveGrey,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
