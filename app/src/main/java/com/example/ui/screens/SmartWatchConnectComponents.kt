package com.example.ui.screens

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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SmartWatchConnectUiState
import com.example.data.SmartWatchDeviceItem
import com.example.data.WatchConnectionStatus
import com.example.data.WatchVisualStyle
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.PureWhite
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BluetoothStatusBannerCard(
    bluetoothEnabled: Boolean,
    isDisconnected: Boolean,
    onToggleBluetooth: (Boolean) -> Unit,
    onReconnectTap: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(
                width = 1.2.dp,
                color = if (bluetoothEnabled) Color(0xFF4CD964) else Color(0xFFD5E0DA)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("smart_watch_bluetooth_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (bluetoothEnabled) Color(0xFF47C757).copy(alpha = 0.18f)
                            else Color(0xFF64748B).copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (bluetoothEnabled) Color(0xFF4CD964) else Color(0xFF64748B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (bluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                            contentDescription = if (bluetoothEnabled) "Bluetooth On" else "Bluetooth Off",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (bluetoothEnabled) "Bluetooth is ON" else "Bluetooth is OFF",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                    Text(
                        text = if (bluetoothEnabled) "Turn on nearby devices to pair" else "Turn ON Bluetooth to connect your watch",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }

                Switch(
                    checked = bluetoothEnabled,
                    onCheckedChange = onToggleBluetooth,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = Color(0xFF4CD964),
                        uncheckedThumbColor = PureWhite,
                        uncheckedTrackColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier.testTag("smart_watch_bluetooth_switch")
                )
            }
        }

        if (isDisconnected) {
            Surface(
                onClick = onReconnectTap,
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF3E1818),
                border = BorderStroke(1.2.dp, Color(0xFFF87171)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("watch_disconnected_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reconnect Watch",
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Watch Disconnected - Tap to Reconnect",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFEE2E2),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFEF4444)
                    ) {
                        Text(
                            text = "Reconnect",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartWatchHeroConnectionCard(
    watchState: SmartWatchConnectUiState,
    onSearchDevicesClick: () -> Unit,
    onReconnectClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "watch_sync_anim")
    val pulseFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_dot"
    )
    val dotPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loading_dots"
    )

    val stepsFormatted = NumberFormat.getIntegerInstance(Locale.US).format(watchState.stepsSynced)
    val isConnected = watchState.connectionStatus == WatchConnectionStatus.CONNECTED
    val isPairing = watchState.connectionStatus == WatchConnectionStatus.PAIRING
    val isDisconnected = watchState.connectionStatus == WatchConnectionStatus.DISCONNECTED

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0xFF2B7A56)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smart_watch_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF135C3F), ForestGreenMid, Color(0xFF073120))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Visual Connection Diagram: Bluetooth Icon <--dotted--> Center Green-Strap Watch <--dotted--> Phone Icon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cy = size.height * 0.50f
                        val leftX = 34.dp.toPx()
                        val rightX = size.width - 34.dp.toPx()
                        val centerLeftEdge = size.width * 0.5f - 62.dp.toPx()
                        val centerRightEdge = size.width * 0.5f + 62.dp.toPx()

                        val lineColor = when {
                            isDisconnected -> Color(0xFFF87171).copy(alpha = 0.65f)
                            else -> Color(0xFF7BE86E)
                        }
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), -pulseFraction * 44f)

                        // Left curved dotted arc: Bluetooth -> Watch
                        val leftPath = Path().apply {
                            moveTo(leftX + 18.dp.toPx(), cy)
                            quadraticTo(
                                (leftX + centerLeftEdge) * 0.5f,
                                cy - 22.dp.toPx(),
                                centerLeftEdge,
                                cy - 4.dp.toPx()
                            )
                        }
                        drawPath(
                            path = leftPath,
                            color = lineColor,
                            style = Stroke(width = 2.4.dp.toPx(), pathEffect = dashEffect, cap = StrokeCap.Round)
                        )

                        // Right curved dotted arc: Watch -> Phone
                        val rightPath = Path().apply {
                            moveTo(centerRightEdge, cy - 4.dp.toPx())
                            quadraticTo(
                                (centerRightEdge + rightX) * 0.5f,
                                cy - 22.dp.toPx(),
                                rightX - 18.dp.toPx(),
                                cy
                            )
                        }
                        drawPath(
                            path = rightPath,
                            color = lineColor,
                            style = Stroke(width = 2.4.dp.toPx(), pathEffect = dashEffect, cap = StrokeCap.Round)
                        )

                        // Animated traveling glow pulses along the green dotted connection lines
                        if (!isDisconnected) {
                            val lx = (leftX + 18.dp.toPx()) + (centerLeftEdge - (leftX + 18.dp.toPx())) * pulseFraction
                            val ly = cy - kotlin.math.sin(pulseFraction * kotlin.math.PI).toFloat() * 14.dp.toPx()
                            drawCircle(color = LimeAccent.copy(alpha = 0.45f), radius = 7.dp.toPx(), center = Offset(lx, ly))
                            drawCircle(color = PureWhite, radius = 3.2.dp.toPx(), center = Offset(lx, ly))

                            val rx = centerRightEdge + ((rightX - 18.dp.toPx()) - centerRightEdge) * pulseFraction
                            val ry = cy - kotlin.math.sin(pulseFraction * kotlin.math.PI).toFloat() * 14.dp.toPx()
                            drawCircle(color = LimeAccent.copy(alpha = 0.45f), radius = 7.dp.toPx(), center = Offset(rx, ry))
                            drawCircle(color = PureWhite, radius = 3.2.dp.toPx(), center = Offset(rx, ry))
                        }
                    }

                    // Left Bluetooth Ring
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 6.dp)
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF196E4B).copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF288E60)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = "Bluetooth Signal",
                                tint = LimeAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Center Smart Watch with Green Strap & Live Face Metrics
                    HeroGreenStrapSmartWatch(
                        stepsLabel = stepsFormatted,
                        heartRateBpm = watchState.heartRateBpm,
                        sleepLabel = watchState.sleepFormatted,
                        isDisconnected = isDisconnected,
                        isPairing = isPairing
                    )

                    // Right Phone Ring
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 6.dp)
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF196E4B).copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF288E60)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Smartphone,
                                contentDescription = "WalkSuraksha App",
                                tint = LimeAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Connect Your Smart Watch",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    ),
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Pair your wearable to sync steps, heart rate & sleep automatically.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = Color(0xFFD6EFE0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Search for Devices Lime Green Pill Button
                val pillShape = RoundedCornerShape(50)
                Surface(
                    onClick = if (isDisconnected) onReconnectClick else onSearchDevicesClick,
                    shape = pillShape,
                    color = Color.Transparent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(48.dp)
                        .clip(pillShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(LimeAccent, LimeBright, Color(0xFF69CA48))
                            )
                        )
                        .testTag("search_for_devices_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isDisconnected) Icons.Rounded.Refresh else Icons.Rounded.Bluetooth,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                watchState.isScanning -> "Searching Devices..."
                                isPairing -> "Pairing ${watchState.selectedWatchName}..."
                                isDisconnected -> "Tap to Reconnect Watch"
                                else -> "Search for Devices"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ForestGreenDeep
                        )
                        if (watchState.isScanning || isPairing) {
                            Spacer(modifier = Modifier.width(8.dp))
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = ForestGreenDeep,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }

                // Below Button: "Searching nearby wearables..." with animated loading dots
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isDisconnected) {
                            "Watch Disconnected - Tap to Reconnect"
                        } else {
                            "Searching nearby wearables..."
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (isDisconnected) Color(0xFFFCA5A5) else Color(0xFFD5F2DE)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(3) { idx ->
                            val active = ((dotPhase.toInt() % 3) == idx)
                            Box(
                                modifier = Modifier
                                    .size(if (active) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDisconnected) Color(0xFFF87171)
                                        else if (active) LimeAccent
                                        else LimeAccent.copy(alpha = 0.45f)
                                    )
                            )
                        }
                    }
                }

                if (isConnected) {
                    Text(
                        text = "${watchState.selectedWatchName} • ${watchState.caloriesSynced} kcal • Auto-sync every 10 mins",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeAccent.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroGreenStrapSmartWatch(
    stepsLabel: String,
    heartRateBpm: Int,
    sleepLabel: String,
    isDisconnected: Boolean,
    isPairing: Boolean
) {
    Box(
        modifier = Modifier.size(width = 122.dp, height = 172.dp),
        contentAlignment = Alignment.Center
    ) {
        // Drawn Smart Watch Body + Green Ribbed Silicone Strap + Circular Glow Ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val strapW = 48.dp.toPx()

            // Top Strap
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF23663B), Color(0xFF3E9C58), Color(0xFF1F5B34))
                ),
                topLeft = Offset(cx - strapW / 2f, 4.dp.toPx()),
                size = Size(strapW, 38.dp.toPx()),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            // Bottom Strap
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF23663B), Color(0xFF3E9C58), Color(0xFF1F5B34))
                ),
                topLeft = Offset(cx - strapW / 2f, size.height - 42.dp.toPx()),
                size = Size(strapW, 38.dp.toPx()),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )

            // Side Metallic Crown Button
            drawRoundRect(
                color = Color(0xFF9FB8AA),
                topLeft = Offset(cx + 50.dp.toPx(), cy - 12.dp.toPx()),
                size = Size(6.dp.toPx(), 20.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )

            // Outer Metallic Watch Case
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF537062), Color(0xFF23372E), Color(0xFF425D50))
                ),
                topLeft = Offset(cx - 52.dp.toPx(), cy - 55.dp.toPx()),
                size = Size(104.dp.toPx(), 110.dp.toPx()),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
            )

            // Dark OLED Screen Face
            drawRoundRect(
                color = Color(0xFF0A1713),
                topLeft = Offset(cx - 46.dp.toPx(), cy - 49.dp.toPx()),
                size = Size(92.dp.toPx(), 98.dp.toPx()),
                cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
            )

            // Circular Fitness Arc Gauge inside Face
            val ringStroke = 3.5.dp.toPx()
            drawArc(
                color = Color(0xFF1F3B2E),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - 38.dp.toPx(), cy - 38.dp.toPx()),
                size = Size(76.dp.toPx(), 76.dp.toPx()),
                style = Stroke(width = ringStroke)
            )
            drawArc(
                color = when {
                    isDisconnected -> Color(0xFFEF4444)
                    isPairing -> Color(0xFFFACC15)
                    else -> Color(0xFF69E45D)
                },
                startAngle = -90f,
                sweepAngle = if (isDisconnected) 90f else 285f,
                useCenter = false,
                topLeft = Offset(cx - 38.dp.toPx(), cy - 38.dp.toPx()),
                size = Size(76.dp.toPx(), 76.dp.toPx()),
                style = Stroke(width = ringStroke, cap = StrokeCap.Round)
            )
        }

        // Watch Face Live Telemetry Readout ("4,500 Steps, 78 bpm, 7h 24m")
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                contentDescription = null,
                tint = LimeAccent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = stepsLabel,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    lineHeight = 18.sp
                ),
                color = PureWhite
            )
            Text(
                text = if (isDisconnected) "Offline" else "Steps",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (isDisconnected) Color(0xFFFCA5A5) else Color(0xFF9EE6B2)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFFB7185),
                    modifier = Modifier.size(9.dp)
                )
                Text(
                    text = "$heartRateBpm bpm",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFE5F6EB)
                )
            }
            Text(
                text = sleepLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.SemiBold),
                color = Color(0xFFB5E4C8)
            )
        }
    }
}

@Composable
fun SelectYourWatchCarousel(
    devices: List<SmartWatchDeviceItem>,
    selectedWatchId: String,
    connectionStatus: WatchConnectionStatus,
    pairingWatchId: String?,
    onConnectDevice: (SmartWatchDeviceItem) -> Unit,
    onDisconnectDevice: () -> Unit,
    onViewAllClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Select Your Watch",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite
            )
            Surface(
                onClick = onViewAllClick,
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                modifier = Modifier.testTag("view_all_watches_button")
            ) {
                Text(
                    text = "View All >",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = LimeAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                devices.forEach { device ->
                    val isSelected = device.id == selectedWatchId
                    val isConnected = isSelected && connectionStatus == WatchConnectionStatus.CONNECTED
                    val isPairingThis = pairingWatchId == device.id ||
                        (isSelected && connectionStatus == WatchConnectionStatus.PAIRING)

                    WatchCarouselItemCard(
                        device = device,
                        isSelected = isSelected,
                        isConnected = isConnected,
                        isPairing = isPairingThis,
                        onButtonClick = {
                            if (isConnected) {
                                onDisconnectDevice()
                            } else {
                                onConnectDevice(device)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WatchCarouselItemCard(
    device: SmartWatchDeviceItem,
    isSelected: Boolean,
    isConnected: Boolean,
    isPairing: Boolean,
    onButtonClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isConnected) Color(0xFFF3FBF4) else PureWhite,
        border = BorderStroke(
            width = if (isConnected || isSelected) 2.dp else 1.dp,
            color = if (isConnected) Color(0xFF42BE52) else Color(0xFFE2EAE4)
        ),
        shadowElevation = if (isConnected) 3.dp else 1.dp,
        modifier = Modifier
            .width(126.dp)
            .testTag("watch_card_${device.id}")
    ) {
        Box(modifier = Modifier.padding(10.dp)) {
            if (isConnected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF42BE52)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected Watch",
                        tint = PureWhite,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Spacer(modifier = Modifier.height(2.dp))
                WatchMiniIllustration(style = device.style)

                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = device.bluetoothVersion,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(2.dp))

                if (isConnected) {
                    Button(
                        onClick = onButtonClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF45BE53),
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("watch_action_${device.id}")
                    ) {
                        Text(
                            text = "Connected ✓",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onButtonClick,
                        enabled = !isPairing,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, Color(0xFF45BE53)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = PureWhite,
                            contentColor = Color(0xFF287D36)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("watch_action_${device.id}")
                    ) {
                        if (isPairing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Color(0xFF287D36),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Pairing...",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = "Connect",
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

@Composable
fun WatchMiniIllustration(style: WatchVisualStyle) {
    Canvas(modifier = Modifier.size(width = 62.dp, height = 74.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val strapColor = when (style) {
            WatchVisualStyle.GREEN_STRAP_PRO -> Color(0xFF2B6F46)
            WatchVisualStyle.SILVER_SPORT_X2 -> Color(0xFF334155)
            WatchVisualStyle.AMOLED_SQUARE_GTS -> Color(0xFF1F2937)
            WatchVisualStyle.CLASSIC_ROUND -> Color(0xFF3F6212)
        }
        val bezelColor = when (style) {
            WatchVisualStyle.GREEN_STRAP_PRO -> Color(0xFF374151)
            WatchVisualStyle.SILVER_SPORT_X2 -> Color(0xFF94A3B8)
            WatchVisualStyle.AMOLED_SQUARE_GTS -> Color(0xFF111827)
            WatchVisualStyle.CLASSIC_ROUND -> Color(0xFF4B5563)
        }

        // Top & Bottom straps
        drawRoundRect(
            color = strapColor,
            topLeft = Offset(cx - 11.dp.toPx(), 2.dp.toPx()),
            size = Size(22.dp.toPx(), 20.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )
        drawRoundRect(
            color = strapColor,
            topLeft = Offset(cx - 11.dp.toPx(), size.height - 22.dp.toPx()),
            size = Size(22.dp.toPx(), 20.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )

        if (style == WatchVisualStyle.AMOLED_SQUARE_GTS) {
            drawRoundRect(
                color = bezelColor,
                topLeft = Offset(cx - 20.dp.toPx(), cy - 22.dp.toPx()),
                size = Size(40.dp.toPx(), 44.dp.toPx()),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF0B1220),
                topLeft = Offset(cx - 17.dp.toPx(), cy - 19.dp.toPx()),
                size = Size(34.dp.toPx(), 38.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
            // Pink/Cyan modern hands
            drawLine(
                color = Color(0xFFEC4899),
                start = Offset(cx, cy),
                end = Offset(cx + 8.dp.toPx(), cy - 9.dp.toPx()),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF22D3EE),
                start = Offset(cx, cy),
                end = Offset(cx - 7.dp.toPx(), cy + 7.dp.toPx()),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(color = bezelColor, radius = 22.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = Color(0xFF0F172A), radius = 18.dp.toPx(), center = Offset(cx, cy))
            val accent = when (style) {
                WatchVisualStyle.SILVER_SPORT_X2 -> Color(0xFFF97316)
                WatchVisualStyle.GREEN_STRAP_PRO -> Color(0xFF4ADE80)
                else -> Color(0xFFA3E635)
            }
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(cx - 14.dp.toPx(), cy - 14.dp.toPx()),
                size = Size(28.dp.toPx(), 28.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawLine(
                color = PureWhite,
                start = Offset(cx, cy),
                end = Offset(cx, cy - 8.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = accent,
                start = Offset(cx, cy),
                end = Offset(cx + 6.dp.toPx(), cy + 4.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun SyncDataChecklistCard(
    watchState: SmartWatchConnectUiState,
    onToggleAutoSync: (Boolean) -> Unit,
    onToggleSleepTracking: (Boolean) -> Unit,
    onManualSyncTap: () -> Unit
) {
    val stepsFormatted = NumberFormat.getIntegerInstance(Locale.US).format(watchState.stepsSynced)
    val isConnected = watchState.connectionStatus == WatchConnectionStatus.CONNECTED

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Sync Data",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF14563B),
                border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Auto Sync",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = LimeAccent
                    )
                    Switch(
                        checked = watchState.autoSyncEnabled,
                        onCheckedChange = onToggleAutoSync,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = Color(0xFF4CD964),
                            uncheckedThumbColor = PureWhite,
                            uncheckedTrackColor = Color(0xFF64748B)
                        ),
                        modifier = Modifier.testTag("smart_watch_auto_sync_switch")
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sync_data_checklist_card")
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                // Row 1: Steps & Distance
                SyncDataMetricRow(
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    iconBg = Color(0xFFE6F6EA),
                    iconTint = Color(0xFF2E9E44),
                    title = "Steps & Distance",
                    subtitle = "$stepsFormatted steps • ${String.format(Locale.US, "%.1f", watchState.distanceKmSynced)} km synced",
                    isSynced = isConnected,
                    onClick = onManualSyncTap
                )

                HorizontalDivider(color = Color(0xFFEEF3EF))

                // Row 2: Heart Rate
                SyncDataMetricRow(
                    icon = Icons.Rounded.Favorite,
                    iconBg = Color(0xFFFDECEC),
                    iconTint = Color(0xFFE53935),
                    title = "Heart Rate",
                    subtitle = "${watchState.heartRateBpm} bpm • Live syncing",
                    isSynced = isConnected,
                    onClick = onManualSyncTap
                )

                HorizontalDivider(color = Color(0xFFEEF3EF))

                // Row 3: Sleep Tracking with Grey Toggle Off (interactive)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1EBFA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = "Sleep Tracking",
                            tint = Color(0xFF7E57C2),
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sleep Tracking",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = "${watchState.sleepFormatted} • Last night",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }

                    Switch(
                        checked = watchState.sleepTrackingEnabled,
                        onCheckedChange = onToggleSleepTracking,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = Color(0xFF4CD964),
                            uncheckedThumbColor = PureWhite,
                            uncheckedTrackColor = Color(0xFFC5CDD5)
                        ),
                        modifier = Modifier.testTag("sleep_tracking_switch")
                    )
                }

                HorizontalDivider(color = Color(0xFFEEF3EF))

                // Calories & 10-min Firebase auto-sync status footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFEF6C00),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${watchState.caloriesSynced} kcal synced",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenDeep
                        )
                    }
                    Text(
                        text = if (watchState.autoSyncEnabled) {
                            "${watchState.lastSyncedLabel} • 10m Firebase"
                        } else {
                            watchState.lastSyncedLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncDataMetricRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    isSynced: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }

        if (isSynced) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Synced",
                    tint = Color(0xFF39B54A),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Synced",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF288E36)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFFEE2E2)
            ) {
                Text(
                    text = "Offline",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFB91C1C),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun SmartWatchActivityBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onInsuranceClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmartWatchBottomNavItem("Home", Icons.Rounded.Home, active = false, onClick = onHomeClick, testTag = "watch_nav_home", modifier = Modifier.weight(1f))
            SmartWatchBottomNavItem("Activity", Icons.AutoMirrored.Rounded.DirectionsRun, active = true, onClick = onActivityClick, testTag = "watch_nav_activity", modifier = Modifier.weight(1f))
            SmartWatchBottomNavItem("Rewards", Icons.Rounded.CardGiftcard, active = false, onClick = onRewardsClick, testTag = "watch_nav_rewards", modifier = Modifier.weight(1f))
            SmartWatchBottomNavItem("Insurance", Icons.Rounded.Shield, active = false, onClick = onInsuranceClick, testTag = "watch_nav_insurance", modifier = Modifier.weight(1f))
            SmartWatchBottomNavItem("Profile", Icons.Rounded.AccountCircle, active = false, onClick = onProfileClick, testTag = "watch_nav_profile", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SmartWatchBottomNavItem(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val inactiveColor = Color(0xFF6B7280)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (active) LimeAccent else Color.Transparent,
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) ForestGreenDeep else inactiveColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                color = if (active) ForestGreenDeep else inactiveColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
