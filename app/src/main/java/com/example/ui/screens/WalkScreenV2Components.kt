package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate as drawRotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppDestination
import com.example.data.GpsWalkMode
import com.example.data.GpsWalkSummary
import com.example.data.HyderabadWalkingRoute
import com.example.data.LiveGpsSessionState
import com.example.ui.components.WalkSurakshaBrandWordmark
import com.example.ui.components.WalkSurakshaShieldFootprintLeafLogo
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkGoldCoin
import com.example.ui.theme.WalkGoldDark
import com.example.ui.theme.WalkGoldLight
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

// Exact Walk Screen V2 Design System Tokens (matching attached reference)
internal val WalkDeepTealTop = Color(0xFF062E2B)
internal val WalkDeepTealBottom = Color(0xFF0B4F4A)
internal val WalkGlassCardBg = Color(0xFF0D443F)
internal val WalkGlassCardBorder = Color(0xFF287269)
internal val WalkMintLimeStart = Color(0xFFA8F08B)
internal val WalkMintLimeEnd = Color(0xFF68CE80)
internal val WalkMintDarkInk = Color(0xFF06322C)
internal val WalkRouteBlue = Color(0xFF1D7AFC)
internal val WalkRouteRed = Color(0xFFE53935)
internal val WalkSafetyRed = Color(0xFFEF4444)
internal val WalkWhatsAppGreen = Color(0xFF25D366)
internal val WalkWhatsAppDeep = Color(0xFF1DA851)
internal val WalkGoldGlowStart = Color(0xFFF6C652)
internal val WalkGoldGlowEnd = Color(0xFFB37612)
internal val WalkMapBgLight = Color(0xFFF4F6F1)

// Stylized road polyline for Hyderabad Green Park -> Main Road -> Lake View fallback map
private val RefRouteNodes: List<Offset> = listOf(
    Offset(0.16f, 0.72f),
    Offset(0.24f, 0.65f),
    Offset(0.32f, 0.61f),
    Offset(0.45f, 0.72f),
    Offset(0.56f, 0.60f),
    Offset(0.62f, 0.44f),
    Offset(0.55f, 0.34f),
    Offset(0.48f, 0.44f),
    Offset(0.40f, 0.39f),
    Offset(0.39f, 0.50f),
    Offset(0.51f, 0.56f),
    Offset(0.64f, 0.43f),
    Offset(0.73f, 0.32f)
)

private fun interpolateRouteNode(progress: Float): Offset {
    val clamped = progress.coerceIn(0f, 1f)
    val scaled = clamped * (RefRouteNodes.size - 1)
    val idx = scaled.toInt().coerceIn(0, RefRouteNodes.lastIndex - 1)
    val localT = (scaled - idx).coerceIn(0f, 1f)
    val a = RefRouteNodes[idx]
    val b = RefRouteNodes[idx + 1]
    return Offset(
        x = a.x + (b.x - a.x) * localT,
        y = a.y + (b.y - a.y) * localT
    )
}

internal fun isGoogleMapsKeyReady(): Boolean {
    val key = BuildConfig.MAPS_API_KEY.trim()
    return key.isNotEmpty() &&
        !key.contains("DEFAULT_VALUE", ignoreCase = true) &&
        !key.equals("YOUR_API_KEY", ignoreCase = true) &&
        key.length >= 20
}

@Composable
internal fun WalkStaggerFadeUp(
    delayMillis: Int,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(420, easing = FastOutSlowInEasing)) +
            slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = tween(420, easing = FastOutSlowInEasing)
            )
    ) {
        content()
    }
}

@Composable
internal fun rememberInteractiveScale(interactionSource: MutableInteractionSource): Float {
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val targetScale = when {
        isPressed -> 0.97f
        isHovered -> 1.02f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "interactive_scale"
    )
    return scale
}

@Composable
internal fun WalkScreenV2TopHeader(
    isTracking: Boolean,
    isPaused: Boolean,
    onBellClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "live_gps_dot")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.38f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brand Logo Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                WalkSurakshaShieldFootprintLeafLogo(modifier = Modifier.size(38.dp))
                WalkSurakshaBrandWordmark(
                    subtitle = "నడవండి • సురక్షితంగా ఉండండి",
                    fontSizeSp = 19f
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Surface(
                        onClick = onBellClick,
                        shape = CircleShape,
                        color = Color(0xFF0C4842),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("walk_bell_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = (-8).dp, y = 8.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(WalkSafetyRed)
                            .border(1.5.dp, WalkDeepTealTop, CircleShape)
                    )
                }

                Box(contentAlignment = Alignment.BottomEnd) {
                    Surface(
                        onClick = onProfileClick,
                        shape = CircleShape,
                        color = Color(0xFF0C4842),
                        border = BorderStroke(2.dp, Color(0xFF7BE69A)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("walk_profile_button")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_aarav_adult_avatar_1797412450196),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4ADE80))
                            .border(1.5.dp, WalkDeepTealTop, CircleShape)
                    )
                }
            }
        }

        // Title "Walk వాక్." + LIVE GPS లైవ్ badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0D594B),
                    border = BorderStroke(1.dp, Color(0xFF3FD689).copy(alpha = 0.5f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = Color(0xFF5CE698),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "Walk",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "వాక్",
                            fontFamily = NotoSansTeluguFamily,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite.copy(alpha = 0.96f),
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Box(
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF52E090))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(74.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF7CE8A0))
                    )
                }
            }

            // LIVE GPS Badge with red dot
            val statusColor = when {
                isPaused -> Color(0xFFF59E0B)
                isTracking -> WalkSafetyRed
                else -> WalkSafetyRed
            }
            val badgeLabel = when {
                isPaused -> "PAUSED పాజ్"
                else -> "LIVE GPS లైవ్"
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF0A3935).copy(alpha = 0.92f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                modifier = Modifier.testTag("live_gps_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(if (isPaused) 1f else dotAlpha)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = badgeLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
internal fun WalkLiveGpsMapCard(
    session: LiveGpsSessionState,
    hasLocationPermission: Boolean,
    liveLatLng: Pair<Double, Double>,
    compassDegrees: Float,
    onRequestPermission: () -> Unit,
    onRecenterNotice: (String) -> Unit
) {
    val mapsKeyReady = remember { isGoogleMapsKeyReady() }
    val progress = (session.completedKm / session.targetDistanceKm.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
    var userZoom by remember { mutableFloatStateOf(1f) }
    var recenterTrigger by remember { mutableStateOf(0) }

    val pulse = rememberInfiniteTransition(label = "walker_map_pulse")
    val bobOffset by pulse.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (session.mode == GpsWalkMode.RUN) 340 else 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "walker_bob"
    )
    val blueHalo by pulse.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blue_dot_halo"
    )

    // Gold glowing outer card frame rounded 24px
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WalkMapBgLight,
        shadowElevation = 14.dp,
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.linearGradient(
                listOf(WalkGoldLight, WalkGoldCoin, WalkGoldDark, WalkGoldLight)
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = WalkGoldCoin.copy(alpha = 0.4f),
                spotColor = WalkGoldCoin.copy(alpha = 0.4f)
            )
            .testTag("walk_live_map_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (mapsKeyReady) {
                RealGoogleMapLayer(
                    session = session,
                    hasLocationPermission = hasLocationPermission,
                    liveLatLng = liveLatLng,
                    recenterTrigger = recenterTrigger,
                    bobOffset = bobOffset
                )
            } else {
                StyledLiveGpsCanvasMap(
                    progress = progress,
                    isTracking = session.isTracking && !session.isPaused,
                    isRunMode = session.mode == GpsWalkMode.RUN,
                    zoom = userZoom,
                    bobOffset = if (session.isTracking && !session.isPaused) bobOffset else 0f,
                    blueHaloScale = blueHalo,
                    onZoomChange = { next -> userZoom = next.coerceIn(0.9f, 2.2f) }
                )
            }

            // Top-Left Overlay: Live GPS లైవ్ మ్యాప్
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8E5)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Navigation,
                        contentDescription = null,
                        tint = WalkRouteBlue,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(45f)
                    )
                    Column {
                        Text(
                            text = "Live GPS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF102A26),
                            lineHeight = 14.sp
                        )
                        Text(
                            text = "లైవ్ మ్యాప్",
                            fontFamily = NotoSansTeluguFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF47635E),
                            lineHeight = 12.sp
                        )
                    }
                }
            }

            // Top-Right Overlay: Total Distance
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8E5)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GpsFixed,
                        contentDescription = null,
                        tint = WalkDeepTealBottom,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = String.format(Locale.US, "%.1f km", session.targetDistanceKm),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF102A26),
                            lineHeight = 14.sp
                        )
                        Text(
                            text = "మొత్తం దూరం",
                            fontFamily = NotoSansTeluguFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF47635E),
                            lineHeight = 12.sp
                        )
                    }
                }
            }

            // Right Side: Compass & Recenter Button
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp, top = 56.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(28.dp)) {
                            drawRotate(-compassDegrees) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val northPath = Path().apply {
                                    moveTo(cx, 2f)
                                    lineTo(cx - 5f, cy)
                                    lineTo(cx + 5f, cy)
                                    close()
                                }
                                drawPath(northPath, color = WalkSafetyRed)
                                val southPath = Path().apply {
                                    moveTo(cx, size.height - 2f)
                                    lineTo(cx - 5f, cy)
                                    lineTo(cx + 5f, cy)
                                    close()
                                }
                                drawPath(southPath, color = Color(0xFF334155))
                            }
                        }
                        Text(
                            text = "N",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WalkDeepTealTop,
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 1.dp)
                        )
                    }
                }

                Surface(
                    onClick = {
                        userZoom = 1f
                        recenterTrigger++
                        if (!hasLocationPermission) {
                            onRequestPermission()
                        } else {
                            onRecenterNotice("Centered on live GPS location")
                        }
                    },
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("map_recenter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Recenter GPS Map",
                            tint = if (hasLocationPermission) WalkRouteBlue else WalkDeepTealBottom,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bottom-Left Overlay: GPS Accuracy Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0A4D41).copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Radar,
                        contentDescription = null,
                        tint = Color(0xFF7CE8A0),
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = "GPS Accuracy ${session.accuracyMeters} m",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            lineHeight = 13.sp
                        )
                        Text(
                            text = if (!mapsKeyReady) {
                                "Add MAPS_API_KEY for map tiles"
                            } else {
                                "GPS ఖచ్చితత్వం"
                            },
                            fontFamily = NotoSansTeluguFamily,
                            fontSize = 9.5.sp,
                            color = PureWhite.copy(alpha = 0.85f),
                            lineHeight = 11.sp
                        )
                    }
                }
            }

            // Bottom-Right Overlay: Route Progress Legend
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8E5)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(WalkRouteBlue)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f km Completed", session.completedKm),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF102A26)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, WalkRouteRed, CircleShape)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f km Remaining", session.remainingKm),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF102A26)
                        )
                    }
                }
            }

            // Location Permission Pill if not granted
            if (!hasLocationPermission) {
                Surface(
                    onClick = onRequestPermission,
                    shape = RoundedCornerShape(50),
                    color = WalkRouteBlue,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 60.dp)
                        .height(48.dp)
                        .testTag("grant_location_permission_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Enable Live GPS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RealGoogleMapLayer(
    session: LiveGpsSessionState,
    hasLocationPermission: Boolean,
    liveLatLng: Pair<Double, Double>,
    recenterTrigger: Int,
    bobOffset: Float
) {
    val allRouteLatLng = remember {
        HyderabadWalkingRoute.waypoints.map { LatLng(it.first, it.second) }
    }
    val progress = (session.completedKm / session.targetDistanceKm.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
    val splitIndex = (progress * allRouteLatLng.lastIndex).toInt().coerceIn(0, allRouteLatLng.lastIndex)
    val currentCoord = remember(progress, liveLatLng) {
        val routeCoord = HyderabadWalkingRoute.interpolateCoordinate(progress)
        LatLng(routeCoord.first, routeCoord.second)
    }

    val completedPoints = remember(splitIndex, currentCoord) {
        val pts = allRouteLatLng.take(splitIndex + 1).toMutableList()
        pts.add(currentCoord)
        pts
    }
    val remainingPoints = remember(splitIndex, currentCoord) {
        val pts = mutableListOf(currentCoord)
        pts.addAll(allRouteLatLng.drop(splitIndex + 1))
        pts
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentCoord, 14.5f)
    }

    LaunchedEffect(recenterTrigger) {
        if (recenterTrigger > 0) {
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(currentCoord, 15.2f))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = hasLocationPermission
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                compassEnabled = false,
                mapToolbarEnabled = false
            )
        ) {
            // Start Pin (Green)
            Marker(
                state = MarkerState(position = allRouteLatLng.first()),
                title = "Start ప్రారంభం",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
            )
            // Destination Pin (Red)
            Marker(
                state = MarkerState(position = allRouteLatLng.last()),
                title = "Destination గమ్యం",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
            )
            // Active Blue Dot Marker
            Marker(
                state = MarkerState(position = currentCoord),
                title = "You (${session.mode.label})",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
            )
            // Completed Blue Solid Polyline
            if (completedPoints.size >= 2) {
                Polyline(
                    points = completedPoints,
                    color = WalkRouteBlue,
                    width = 14f
                )
            }
            // Remaining Red Dashed Polyline
            if (remainingPoints.size >= 2) {
                Polyline(
                    points = remainingPoints,
                    color = WalkRouteRed,
                    width = 11f,
                    pattern = listOf(Dash(24f), Gap(16f))
                )
            }
        }

        // Animated male walker avatar badge floating cleanly at map center reference point
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 52.dp)
                .offset { IntOffset(0, bobOffset.roundToInt()) }
        ) {
            MaleWalkerBadge(isRunMode = session.mode == GpsWalkMode.RUN)
        }
    }
}

@Composable
private fun StyledLiveGpsCanvasMap(
    progress: Float,
    isTracking: Boolean,
    isRunMode: Boolean,
    zoom: Float,
    bobOffset: Float,
    blueHaloScale: Float,
    onZoomChange: (Float) -> Unit
) {
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoomChange, _ ->
                    onZoomChange(zoom * zoomChange)
                }
            }
    ) {
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Map soft ivory-grey base
            drawRect(color = Color(0xFFF3F4EE))

            // Parks (Soft Sage Green)
            drawRoundRect(
                color = Color(0xFFD6EACA),
                topLeft = Offset(w * 0.28f, h * 0.04f),
                size = Size(w * 0.28f, h * 0.30f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = Color(0xFFCFE6C2),
                topLeft = Offset(w * 0.02f, h * 0.22f),
                size = Size(w * 0.14f, h * 0.44f),
                cornerRadius = CornerRadius(20f, 20f)
            )
            drawRoundRect(
                color = Color(0xFFCFE6C2),
                topLeft = Offset(w * 0.68f, h * 0.56f),
                size = Size(w * 0.28f, h * 0.36f),
                cornerRadius = CornerRadius(28f, 28f)
            )

            // Lake View water body (Soft Sky Blue)
            val lakePath = Path().apply {
                moveTo(w * 0.42f, h * 1.0f)
                quadraticTo(w * 0.58f, h * 0.72f, w * 0.80f, h * 0.54f)
                lineTo(w * 1.0f, h * 0.40f)
                lineTo(w * 1.0f, h * 0.60f)
                lineTo(w * 0.74f, h * 0.88f)
                lineTo(w * 0.62f, h * 1.0f)
                close()
            }
            drawPath(lakePath, color = Color(0xFFB5DCF6))

            // Subtle white urban road grid
            val roadColor = Color(0xFFFFFFFF)
            for (i in 1..7) {
                val x = w * (i * 0.13f)
                drawLine(roadColor, Offset(x, 0f), Offset(x - 24f, h), strokeWidth = 5f)
            }
            for (j in 1..5) {
                val y = h * (j * 0.18f)
                drawLine(roadColor, Offset(0f, y), Offset(w, y - 14f), strokeWidth = 6f)
            }
            // Main Road diagonal
            drawLine(
                color = Color(0xFFFFFDF7),
                start = Offset(w * 0.42f, h),
                end = Offset(w * 0.90f, h * 0.22f),
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )

            // Decorative trees inside parks
            val trees = listOf(
                0.08f to 0.30f, 0.05f to 0.42f, 0.11f to 0.52f,
                0.35f to 0.14f, 0.47f to 0.12f, 0.52f to 0.22f,
                0.76f to 0.70f, 0.86f to 0.74f, 0.79f to 0.82f
            )
            trees.forEach { (tx, ty) ->
                drawCircle(color = Color(0xFF91C97B), radius = 9f, center = Offset(w * tx, h * ty))
                drawCircle(color = Color(0xFF72B45C), radius = 5.5f, center = Offset(w * tx - 1.5f, h * ty - 1.5f))
            }

            // Convert route nodes to canvas offsets
            val nodeOffsets = RefRouteNodes.map { Offset(w * it.x, h * it.y) }
            val activePosNorm = interpolateRouteNode(progress)
            val activePos = Offset(w * activePosNorm.x, h * activePosNorm.y)
            val splitFloat = progress.coerceIn(0f, 1f) * (nodeOffsets.size - 1)
            val splitIdx = splitFloat.toInt().coerceIn(0, nodeOffsets.lastIndex - 1)

            // Remaining route: RED dashed line
            val remPath = Path().apply {
                moveTo(activePos.x, activePos.y)
                for (i in (splitIdx + 1)..nodeOffsets.lastIndex) {
                    lineTo(nodeOffsets[i].x, nodeOffsets[i].y)
                }
            }
            drawPath(
                path = remPath,
                color = WalkRouteRed,
                style = Stroke(
                    width = 6f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )

            // Completed route: BLUE solid glow + solid line
            val compPath = Path().apply {
                moveTo(nodeOffsets.first().x, nodeOffsets.first().y)
                for (i in 1..splitIdx) {
                    lineTo(nodeOffsets[i].x, nodeOffsets[i].y)
                }
                lineTo(activePos.x, activePos.y)
            }
            drawPath(
                path = compPath,
                color = WalkRouteBlue.copy(alpha = 0.28f),
                style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = compPath,
                color = WalkRouteBlue,
                style = Stroke(width = 7.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Small white-blue waypoint dots along completed path
            for (i in 1..splitIdx step 2) {
                drawCircle(color = PureWhite, radius = 6.5f, center = nodeOffsets[i])
                drawCircle(color = WalkRouteBlue, radius = 3.8f, center = nodeOffsets[i])
            }

            // Live User Location Blue Dot Halo
            drawCircle(
                color = WalkRouteBlue.copy(alpha = if (isTracking) 0.25f else 0.16f),
                radius = 18f * blueHaloScale,
                center = activePos
            )
            drawCircle(color = PureWhite, radius = 9f, center = activePos)
            drawCircle(color = WalkRouteBlue, radius = 6f, center = activePos)
        }

        // Map landmark labels
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 34.dp, end = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Green Park",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF286039)
            )
            Text(
                text = "గ్రీన్ పార్క్",
                fontFamily = NotoSansTeluguFamily,
                fontSize = 8.5.sp,
                color = Color(0xFF286039)
            )
        }

        // Start Pin Pill
        val startOffset = RefRouteNodes.first()
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PureWhite.copy(alpha = 0.96f),
            shadowElevation = 3.dp,
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (wPx * startOffset.x - 42).roundToInt().coerceAtLeast(16),
                        y = (hPx * startOffset.y + 10).roundToInt().coerceAtMost((hPx - 110).roundToInt())
                    )
                }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Start",
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Start ప్రారంభం",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF102A26)
                )
            }
        }

        // Destination Pin Pill
        val destOffset = RefRouteNodes.last()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset {
                IntOffset(
                    x = (wPx * destOffset.x - 108).roundToInt().coerceAtLeast(40),
                    y = (hPx * destOffset.y - 68).roundToInt().coerceAtLeast(12)
                )
            }
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PureWhite.copy(alpha = 0.96f),
                shadowElevation = 3.dp
            ) {
                Text(
                    text = "Destination గమ్యం",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF102A26),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = "Destination",
                tint = WalkRouteRed,
                modifier = Modifier.size(28.dp)
            )
        }

        // Animated Male Walker Sprite Badge moving along active progress
        val activeNorm = interpolateRouteNode(progress)
        Box(
            modifier = Modifier.offset {
                val badgePx = with(density) { 58.dp.toPx() }
                IntOffset(
                    x = (wPx * activeNorm.x - badgePx * 0.45f).roundToInt().coerceIn(8, (wPx - badgePx - 8).roundToInt()),
                    y = (hPx * activeNorm.y - badgePx - 14f + bobOffset).roundToInt().coerceIn(8, (hPx - badgePx - 48).roundToInt())
                )
            }
        ) {
            MaleWalkerBadge(isRunMode = isRunMode)
        }
    }
}

@Composable
private fun MaleWalkerBadge(isRunMode: Boolean) {
    Surface(
        shape = CircleShape,
        color = PureWhite,
        shadowElevation = 8.dp,
        border = BorderStroke(
            width = 2.5.dp,
            color = if (isRunMode) Color(0xFFF97316) else WalkRouteBlue
        ),
        modifier = Modifier.size(58.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_male_walker_pin_1797646211300),
            contentDescription = "Animated Male Walker",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
internal fun WalkStatsFourCardsRow(
    session: LiveGpsSessionState,
    dailyStepsTotal: Int
) {
    val numFmt = remember { NumberFormat.getNumberInstance(Locale.US) }
    val displaySteps = if (session.stepsCount > 0) session.stepsCount else dailyStepsTotal
    val mins = session.elapsedSeconds / 60
    val secs = session.elapsedSeconds % 60
    val formattedTime = String.format(Locale.US, "%02d:%02d", mins, secs)
    val formattedDist = String.format(Locale.US, "%.2f", session.completedKm)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WalkStatGlassCard(
            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
            iconColor = Color(0xFF3CE088),
            iconCircleBg = Color(0xFF105D46),
            value = numFmt.format(displaySteps),
            unitSuffix = null,
            titleEn = "Steps",
            titleTe = "అడుగులు",
            modifier = Modifier.weight(1f)
        )
        WalkStatGlassCard(
            icon = Icons.Rounded.LocationOn,
            iconColor = Color(0xFF4CA5FF),
            iconCircleBg = Color(0xFF124675),
            value = formattedDist,
            unitSuffix = " km",
            titleEn = "Distance",
            titleTe = "దూరం",
            modifier = Modifier.weight(1f)
        )
        WalkStatGlassCard(
            icon = Icons.Rounded.Timer,
            iconColor = Color(0xFFF6C64A),
            iconCircleBg = Color(0xFF6B5313),
            value = formattedTime,
            unitSuffix = null,
            titleEn = "Time",
            titleTe = "సమయం",
            modifier = Modifier.weight(1f)
        )
        WalkStatGlassCard(
            icon = Icons.Rounded.LocalFireDepartment,
            iconColor = Color(0xFFFF7A7A),
            iconCircleBg = Color(0xFF6A2A2D),
            value = session.caloriesKcal.toString(),
            unitSuffix = null,
            titleEn = "Calories",
            titleTe = "క్యాలరీలు",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun WalkStatGlassCard(
    icon: ImageVector,
    iconColor: Color,
    iconCircleBg: Color,
    value: String,
    unitSuffix: String?,
    titleEn: String,
    titleTe: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberInteractiveScale(interactionSource)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = WalkGlassCardBg.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.16f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {}
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconCircleBg)
                    .border(1.dp, iconColor.copy(alpha = 0.45f), CircleShape)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = value,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite,
                    maxLines = 1,
                    softWrap = false
                )
                if (unitSuffix != null) {
                    Text(
                        text = unitSuffix,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }
            }
            Text(
                text = titleEn,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = PureWhite.copy(alpha = 0.90f),
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = titleTe,
                fontFamily = NotoSansTeluguFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFFBBDCD6),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun WalkRunV2ToggleBar(
    selectedMode: GpsWalkMode,
    onSelectMode: (GpsWalkMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF073632),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.16f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WalkModeSegment(
                selected = selectedMode == GpsWalkMode.WALK,
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                titleEn = "Walk",
                titleTe = "వాక్",
                onClick = { onSelectMode(GpsWalkMode.WALK) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("walk_mode_tab")
            )
            WalkModeSegment(
                selected = selectedMode == GpsWalkMode.RUN,
                icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                titleEn = "Run",
                titleTe = "పరుగు",
                onClick = { onSelectMode(GpsWalkMode.RUN) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("run_mode_tab")
            )
        }
    }
}

@Composable
private fun WalkModeSegment(
    selected: Boolean,
    icon: ImageVector,
    titleEn: String,
    titleTe: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberInteractiveScale(interactionSource)
    val contentColor by animateColorAsState(
        targetValue = if (selected) WalkMintDarkInk else PureWhite.copy(alpha = 0.78f),
        label = "mode_content_color"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(13.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(WalkMintLimeStart, WalkMintLimeEnd))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titleEn,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = titleEn,
                    fontSize = 13.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    lineHeight = 15.sp
                )
                Text(
                    text = titleTe,
                    fontFamily = NotoSansTeluguFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = contentColor.copy(alpha = if (selected) 0.90f else 0.72f),
                    lineHeight = 12.sp
                )
            }
        }
    }
}

@Composable
internal fun WalkPrimaryControlsRow(
    isTracking: Boolean,
    isPaused: Boolean,
    onStartOrPause: () -> Unit,
    onStop: () -> Unit
) {
    val primaryInteraction = remember { MutableInteractionSource() }
    val primaryScale = rememberInteractiveScale(primaryInteraction)
    val stopInteraction = remember { MutableInteractionSource() }
    val stopScale = rememberInteractiveScale(stopInteraction)

    val primaryIcon = when {
        !isTracking || isPaused -> Icons.Rounded.PlayArrow
        else -> Icons.Rounded.Pause
    }
    val primaryTitleEn = when {
        !isTracking -> "Start"
        isPaused -> "Resume"
        else -> "Pause"
    }
    val primaryTitleTe = when {
        !isTracking -> "ప్రారంభించండి"
        isPaused -> "కొనసాగించండి"
        else -> "పాజ్"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Primary Start / Pause / Resume Button — Full Mint Lime Gradient
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, Color(0xFFD5F9B7)),
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .scale(primaryScale)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(WalkMintLimeStart, WalkMintLimeEnd)))
                .clickable(
                    interactionSource = primaryInteraction,
                    indication = null,
                    onClick = onStartOrPause
                )
                .testTag("walk_start_pause_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WalkMintDarkInk)
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = primaryTitleEn,
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = primaryTitleEn,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = WalkMintDarkInk,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = primaryTitleTe,
                        fontFamily = NotoSansTeluguFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = WalkMintDarkInk.copy(alpha = 0.85f),
                        lineHeight = 13.sp
                    )
                }
            }
        }

        // Secondary Stop Button — Safety Red Outline on Dark Glass
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF1F2B2C).copy(alpha = 0.92f),
            shadowElevation = 6.dp,
            border = BorderStroke(1.6.dp, WalkSafetyRed.copy(alpha = 0.85f)),
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .scale(stopScale)
                .clickable(
                    interactionSource = stopInteraction,
                    indication = null,
                    onClick = onStop
                )
                .testTag("walk_stop_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WalkSafetyRed.copy(alpha = 0.20f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = "Stop",
                        tint = WalkSafetyRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "Stop",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF6B6B),
                        lineHeight = 18.sp
                    )
                    Text(
                        text = "ఆపండి",
                        fontFamily = NotoSansTeluguFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF9B9B),
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun WalkCoinsEarnedGoldBanner(
    earnedCoins: Int,
    onViewRewards: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberInteractiveScale(interactionSource)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, WalkGoldLight.copy(alpha = 0.80f)),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(WalkGoldGlowStart, Color(0xFFD2931F), WalkGoldGlowEnd)
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onViewRewards
            )
            .testTag("walk_coins_earned_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFFFFF4BD), Color(0xFFE0A51E)))
                        )
                        .border(1.5.dp, Color(0xFFFFF8D6), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CurrencyRupee,
                        contentDescription = null,
                        tint = Color(0xFF704804),
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column {
                    Text(
                        text = "Coins Earned",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1
                    )
                    Text(
                        text = "సంపాదించిన నాణేలు",
                        fontFamily = NotoSansTeluguFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = PureWhite.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "+$earnedCoins",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFF7D0)
                )
                Surface(
                    onClick = onViewRewards,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF5A3B08).copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.65f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "View",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                lineHeight = 12.sp
                            )
                            Text(
                                text = "వీక్షించండి",
                                fontFamily = NotoSansTeluguFamily,
                                fontSize = 9.sp,
                                color = PureWhite.copy(alpha = 0.90f),
                                lineHeight = 10.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "View Rewards",
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun WalkSafetyUtilityButtonsRow(
    onSafetyClick: () -> Unit,
    onShareLocationClick: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Safety Red Shield Button
        UtilityActionCard(
            icon = Icons.Rounded.Shield,
            iconTint = WalkSafetyRed,
            bgBrush = Brush.verticalGradient(listOf(Color(0xFF0E3F3B), Color(0xFF082D2A))),
            borderColor = WalkSafetyRed.copy(alpha = 0.45f),
            titleEn = "Safety",
            titleTe = "సురక్షితం",
            onClick = onSafetyClick,
            modifier = Modifier
                .weight(0.95f)
                .testTag("walk_safety_button")
        )

        // Share Location Blue Button
        UtilityActionCard(
            icon = Icons.Rounded.LocationOn,
            iconTint = Color(0xFF3FA0FF),
            bgBrush = Brush.verticalGradient(listOf(Color(0xFF0D4150), Color(0xFF082E3A))),
            borderColor = Color(0xFF3FA0FF).copy(alpha = 0.45f),
            titleEn = "Share Location",
            titleTe = "లొకేషన్ షేర్",
            onClick = onShareLocationClick,
            modifier = Modifier
                .weight(1.22f)
                .testTag("walk_share_location_button")
        )

        // WhatsApp Green Button
        UtilityActionCard(
            icon = Icons.Rounded.Share,
            iconTint = PureWhite,
            bgBrush = Brush.horizontalGradient(listOf(WalkWhatsAppGreen, WalkWhatsAppDeep)),
            borderColor = Color(0xFF7AF2A7),
            titleEn = "WhatsApp",
            titleTe = "వాట్సాప్",
            useWhiteText = true,
            onClick = onWhatsAppClick,
            modifier = Modifier
                .weight(1.05f)
                .testTag("walk_whatsapp_button")
        )
    }
}

@Composable
private fun UtilityActionCard(
    icon: ImageVector,
    iconTint: Color,
    bgBrush: Brush,
    borderColor: Color,
    titleEn: String,
    titleTe: String,
    useWhiteText: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberInteractiveScale(interactionSource)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(52.dp)
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titleEn,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
            Column {
                Text(
                    text = titleEn,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 12.sp
                )
                Text(
                    text = titleTe,
                    fontFamily = NotoSansTeluguFamily,
                    fontSize = 9.sp,
                    color = if (useWhiteText) PureWhite.copy(alpha = 0.94f) else Color(0xFFBFDCD6),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 11.sp
                )
            }
        }
    }
}

@Composable
internal fun WalkScreenBottomNavBar(
    rewardBadgeCount: Int,
    onNavigate: (AppDestination) -> Unit
) {
    Surface(
        color = Color(0xF707332F),
        shadowElevation = 16.dp,
        border = BorderStroke(1.dp, WalkGoldCoin.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WalkNavTabItem(
                icon = Icons.Outlined.Home,
                labelEn = "Home",
                labelTe = "హోమ్",
                isActive = false,
                onClick = { onNavigate(AppDestination.WalkAndRun) },
                modifier = Modifier.weight(1f).testTag("walk_nav_home")
            )
            WalkNavTabItem(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                labelEn = "Walk",
                labelTe = "వాక్",
                isActive = true,
                onClick = {},
                modifier = Modifier.weight(1f).testTag("walk_nav_walk")
            )
            WalkNavTabItem(
                icon = Icons.Outlined.Map,
                labelEn = "Routes",
                labelTe = "రూట్స్",
                isActive = false,
                onClick = { onNavigate(AppDestination.Challenges) },
                modifier = Modifier.weight(1f).testTag("walk_nav_routes")
            )
            WalkNavTabItem(
                icon = Icons.Rounded.CardGiftcard,
                labelEn = "Rewards",
                labelTe = "రివార్డ్స్",
                isActive = false,
                badgeText = rewardBadgeCount.coerceAtLeast(1).coerceAtMost(99).toString(),
                onClick = { onNavigate(AppDestination.Reward) },
                modifier = Modifier.weight(1f).testTag("walk_nav_rewards")
            )
            WalkNavTabItem(
                icon = Icons.Outlined.Person,
                labelEn = "Profile",
                labelTe = "ప్రొఫైల్",
                isActive = false,
                onClick = { onNavigate(AppDestination.Account) },
                modifier = Modifier.weight(1f).testTag("walk_nav_profile")
            )
        }
    }
}

@Composable
private fun WalkNavTabItem(
    icon: ImageVector,
    labelEn: String,
    labelTe: String,
    isActive: Boolean,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = Color(0xFF7BEBA0)
    val inactiveColor = Color(0xFFA7C7C0)
    val contentTint = if (isActive) activeColor else inactiveColor

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) Color(0xFF155D4D) else Color.Transparent,
        border = if (isActive) BorderStroke(1.dp, activeColor.copy(alpha = 0.55f)) else null,
        modifier = modifier.height(56.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 3.dp)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = icon,
                        contentDescription = labelEn,
                        tint = contentTint,
                        modifier = Modifier.size(21.dp)
                    )
                    if (badgeText != null) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = 8.dp, y = (-4).dp)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(WalkGoldGlowStart)
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WalkMintDarkInk
                            )
                        }
                    }
                }
                Text(
                    text = labelEn,
                    fontSize = 10.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = contentTint,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = labelTe,
                    fontFamily = NotoSansTeluguFamily,
                    fontSize = 8.5.sp,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = contentTint,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
internal fun ShareLocationConsentDialog(
    liveCoordsText: String,
    onDismiss: () -> Unit,
    onConfirmShare: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A3D38),
        icon = {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = Color(0xFF4CA5FF),
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Share Live Location?\nలైవ్ లొకేషన్ షేర్ చేయాలా?",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "With your consent, your current live GPS link will be shared with your saved Family Group contacts for safety during this walk.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCDE5DF)
                )
                Text(
                    text = "మీ అనుమతితో మాత్రమే మీ ప్రస్తుత GPS లింక్ కుటుంబ సభ్యులకు పంపబడుతుంది.",
                    fontFamily = NotoSansTeluguFamily,
                    fontSize = 12.sp,
                    color = Color(0xFFA7DCD0)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PureWhite.copy(alpha = 0.09f)
                ) {
                    Text(
                        text = liveCoordsText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = WalkGoldLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmShare,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2589F5),
                    contentColor = PureWhite
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Text("I Consent & Share", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel", color = Color(0xFFCDE5DF))
            }
        }
    )
}

@Composable
internal fun WalkCompletedSummaryDialog(
    summary: GpsWalkSummary,
    routeReachedFinish: Boolean,
    elapsedSeconds: Int,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val mins = (elapsedSeconds / 60).coerceAtLeast(summary.durationMinutes)
    val secs = elapsedSeconds % 60
    val timeStr = String.format(Locale.US, "%02d:%02d", mins, secs)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A3D38),
        icon = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(WalkMintLimeStart, WalkMintLimeEnd)))
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = WalkMintDarkInk,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (routeReachedFinish) "Walk Completed!" else "${summary.mode.label} Summary Saved",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite
                )
                Text(
                    text = if (routeReachedFinish) "నడక పూర్తయింది!" else "నడక వివరాలు సేవ్ అయ్యాయి",
                    fontFamily = NotoSansTeluguFamily,
                    fontSize = 13.sp,
                    color = Color(0xFF9EEAB8)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.14f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SummaryMetricItem("Steps అడుగులు", NumberFormat.getNumberInstance(Locale.US).format(summary.steps), Modifier.weight(1f))
                            SummaryMetricItem("Distance దూరం", String.format(Locale.US, "%.2f km", summary.distanceKm), Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SummaryMetricItem("Time సమయం", timeStr, Modifier.weight(1f))
                            SummaryMetricItem("Calories క్యాలరీలు", "${summary.caloriesKcal} kcal", Modifier.weight(1f))
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WalkGoldGlowStart.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, WalkGoldCoin.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Coins Earned నాణేలు",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WalkGoldLight
                        )
                        Text(
                            text = "+${summary.earnedCoins}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WalkGoldCoin
                        )
                    }
                }
                if (summary.savedToFirebase) {
                    Text(
                        text = "✓ Saved to Firestore walk_history & users coins",
                        fontSize = 11.sp,
                        color = Color(0xFF7CE8A0),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onShare()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WalkWhatsAppGreen,
                    contentColor = PureWhite
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share +5 Coins", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, Color(0xFF7CE8A0)),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Done", color = PureWhite)
            }
        }
    )
}

@Composable
private fun SummaryMetricItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PureWhite
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color(0xFFBBDCD6)
        )
    }
}
