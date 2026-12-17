package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GpsWalkMode
import com.example.data.HyderabadWalkingRoute
import com.example.data.LiveGpsSessionState
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefOrange
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private val RouteBlueSolid = Color(0xFF2563EB)
private val RouteRedDashed = Color(0xFFEF4444)
private val RouteBlueSoft = Color(0xFFDBEAFE)
private val RouteBlueInk = Color(0xFF1D4ED8)
private val RouteRedSoft = Color(0xFFFEE2E2)
private val RouteRedInk = Color(0xFFDC2626)

// Normalized map polyline matching Hyderabad MG Road -> KBR Park -> Banjara Hills -> Necklace Sagar Lake
private val NormalizedRouteNodes: List<Offset> = listOf(
    Offset(0.28f, 0.88f), // 0: Start MG Road
    Offset(0.34f, 0.80f), // 1
    Offset(0.40f, 0.72f), // 2: KBR Park edge
    Offset(0.44f, 0.66f), // 3
    Offset(0.47f, 0.61f), // 4
    Offset(0.50f, 0.57f), // 5: Mid junction (~1.20 km)
    Offset(0.57f, 0.52f), // 6
    Offset(0.65f, 0.45f), // 7: Banjara Hills
    Offset(0.63f, 0.34f), // 8: Raj Bhavan Rd
    Offset(0.71f, 0.25f), // 9: Necklace Rd
    Offset(0.78f, 0.14f)  // 10: Finish Flag (Necklace Sagar Lake)
)

private fun interpolateNormalizedRoute(progress: Float): Offset {
    val clamped = progress.coerceIn(0f, 1f)
    val scaled = clamped * (NormalizedRouteNodes.size - 1)
    val idx = scaled.toInt().coerceIn(0, NormalizedRouteNodes.lastIndex - 1)
    val localT = (scaled - idx).coerceIn(0f, 1f)
    val a = NormalizedRouteNodes[idx]
    val b = NormalizedRouteNodes[idx + 1]
    return Offset(
        x = a.x + (b.x - a.x) * localT,
        y = a.y + (b.y - a.y) * localT
    )
}

@Composable
fun WalkingTrackTopBar(
    accuracyMeters: Int,
    isTracking: Boolean,
    isPaused: Boolean,
    routeReachedFinish: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gps_dot_pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gps_dot_alpha"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Brand Top Header matching Reference
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = Color(0xFF134B35),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("walking_track_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // WalkSuraksha emblem + tagline
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF165B3F),
                        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.65f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                contentDescription = stringResource(R.string.brand_title),
                                tint = LimeBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.brand_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Every Step. More Rewards.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = LimeAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onOpenSettings,
                    shape = CircleShape,
                    color = Color(0xFF134B35),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("walking_track_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "GPS Settings",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenNotifications,
                    shape = CircleShape,
                    color = Color(0xFF134B35),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("walking_track_bell_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Route Alerts",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Second Title Strip: Walking Track + Live GPS Hyderabad + GPS Active pill & Accuracy
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Walking Track",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp
                    ),
                    color = PureWhite,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = LimeAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Live GPS \u2022 Hyderabad",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = LimeAccent,
                        maxLines = 1
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF14563B),
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            routeReachedFinish -> LimeBright
                            isPaused -> RefOrange
                            else -> Color(0xFF66E274)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isPaused -> RefOrange
                                        isTracking -> LimeBright.copy(alpha = dotAlpha)
                                        else -> LimeBright
                                    }
                                )
                        )
                        Text(
                            text = when {
                                routeReachedFinish -> "Finish Reached"
                                isPaused -> "GPS Paused"
                                else -> "GPS Active"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GpsFixed,
                        contentDescription = null,
                        tint = LimeAccent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Accuracy \u00B1$accuracyMeters m",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

@Composable
fun HyderabadTwoColorRouteMapCard(
    session: LiveGpsSessionState,
    onMapZoomNotice: (String) -> Unit = {}
) {
    val progress = remember(session.completedKm, session.targetDistanceKm, session.routeReachedFinish) {
        if (session.routeReachedFinish) 1.0f
        else (session.completedKm / session.targetDistanceKm.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
    }
    val liveCoord = remember(progress) {
        HyderabadWalkingRoute.interpolateCoordinate(progress)
    }
    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableFloatStateOf(0f) }
    var panOffsetY by remember { mutableFloatStateOf(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "live_location_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_alpha"
    )

    val junctionNorm = remember(progress) { interpolateNormalizedRoute(progress) }
    val youNorm = remember(progress) {
        val youProgress = (progress - 0.11f).coerceAtLeast(0.05f)
        interpolateNormalizedRoute(youProgress)
    }
    val priyaNorm = remember(progress, session.routeReachedFinish) {
        val priyaProgress = if (session.routeReachedFinish) 0.96f else (progress + 0.14f).coerceAtMost(0.95f)
        interpolateNormalizedRoute(priyaProgress)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF3F1E8),
        border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.85f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .testTag("hyderabad_two_color_map")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(1.0f, 1.85f)
                        val maxShift = (zoomScale - 1f) * 140f
                        panOffset = (panOffset + pan.x).coerceIn(-maxShift, maxShift)
                        panOffsetY = (panOffsetY + pan.y).coerceIn(-maxShift, maxShift)
                    }
                }
        ) {
            val mapW = maxWidth
            val mapH = maxHeight
            val density = LocalDensity.current

            fun mapPointToPx(norm: Offset, widthPx: Float, heightPx: Float): Offset {
                val cx = widthPx / 2f
                val cy = heightPx / 2f
                val rawX = norm.x * widthPx
                val rawY = norm.y * heightPx
                return Offset(
                    x = cx + (rawX - cx) * zoomScale + panOffset,
                    y = cy + (rawY - cy) * zoomScale + panOffsetY
                )
            }

            // Cartographic Hyderabad Map + Two-Color Route Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Base land
                drawRect(color = Color(0xFFF4F1E8))

                // Subtle urban building blocks
                val blockColor = Color(0xFFE9E6DB)
                drawRoundRect(
                    color = blockColor,
                    topLeft = mapPointToPx(Offset(0.05f, 0.28f), w, h),
                    size = Size(w * 0.16f * zoomScale, h * 0.14f * zoomScale),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = blockColor,
                    topLeft = mapPointToPx(Offset(0.46f, 0.16f), w, h),
                    size = Size(w * 0.20f * zoomScale, h * 0.18f * zoomScale),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = blockColor,
                    topLeft = mapPointToPx(Offset(0.44f, 0.65f), w, h),
                    size = Size(w * 0.22f * zoomScale, h * 0.18f * zoomScale),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                // KBR Park lush green polygon on left
                val kbrPath = Path().apply {
                    val p0 = mapPointToPx(Offset(0.04f, 0.36f), w, h)
                    val p1 = mapPointToPx(Offset(0.26f, 0.26f), w, h)
                    val p2 = mapPointToPx(Offset(0.36f, 0.42f), w, h)
                    val p3 = mapPointToPx(Offset(0.38f, 0.62f), w, h)
                    val p4 = mapPointToPx(Offset(0.24f, 0.72f), w, h)
                    val p5 = mapPointToPx(Offset(0.05f, 0.68f), w, h)
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    lineTo(p4.x, p4.y)
                    lineTo(p5.x, p5.y)
                    close()
                }
                drawPath(kbrPath, color = Color(0xFFD0ECC1))

                // Stylized tree clusters inside KBR Park
                val treeSpots = listOf(
                    Offset(0.14f, 0.44f),
                    Offset(0.21f, 0.38f),
                    Offset(0.29f, 0.50f),
                    Offset(0.16f, 0.58f),
                    Offset(0.25f, 0.61f)
                )
                treeSpots.forEach { spot ->
                    val center = mapPointToPx(spot, w, h)
                    drawCircle(
                        color = Color(0xFF9ED489),
                        radius = 12f * zoomScale,
                        center = center
                    )
                }

                // Necklace Sagar Lake blue water body on top-right
                val lakePath = Path().apply {
                    val l0 = mapPointToPx(Offset(0.84f, 0.16f), w, h)
                    val l1 = mapPointToPx(Offset(0.98f, 0.14f), w, h)
                    val l2 = mapPointToPx(Offset(0.99f, 0.52f), w, h)
                    val l3 = mapPointToPx(Offset(0.82f, 0.48f), w, h)
                    val l4 = mapPointToPx(Offset(0.76f, 0.32f), w, h)
                    moveTo(l0.x, l0.y)
                    lineTo(l1.x, l1.y)
                    lineTo(l2.x, l2.y)
                    lineTo(l3.x, l3.y)
                    lineTo(l4.x, l4.y)
                    close()
                }
                drawPath(lakePath, color = Color(0xFF9BD4F6))

                // Small pond bottom center
                val pondCenter = mapPointToPx(Offset(0.45f, 0.80f), w, h)
                drawOval(
                    color = Color(0xFFBEE3F9),
                    topLeft = Offset(pondCenter.x - 24f * zoomScale, pondCenter.y - 12f * zoomScale),
                    size = Size(48f * zoomScale, 24f * zoomScale)
                )

                // Minor white city streets
                val streetColor = Color(0xFFFFFFFF)
                val gridLines = listOf(
                    Offset(0.02f, 0.25f) to Offset(0.98f, 0.12f),
                    Offset(0.02f, 0.72f) to Offset(0.98f, 0.58f),
                    Offset(0.32f, 0.04f) to Offset(0.55f, 0.96f),
                    Offset(0.68f, 0.04f) to Offset(0.82f, 0.96f)
                )
                gridLines.forEach { (start, end) ->
                    drawLine(
                        color = streetColor,
                        start = mapPointToPx(start, w, h),
                        end = mapPointToPx(end, w, h),
                        strokeWidth = 7f * zoomScale,
                        cap = StrokeCap.Round
                    )
                }

                // Major Hyderabad Roads (MG Road / Raj Bhavan Rd / Necklace Rd)
                val majorRoadCasing = Color(0xFFE7CE92)
                val majorRoadFill = Color(0xFFFEEAB6)
                val majorRoads = listOf(
                    Offset(0.0f, 0.34f) to Offset(0.42f, 0.10f),  // Raj Bhavan Rd / MG Rd upper
                    Offset(0.34f, 0.08f) to Offset(0.46f, 0.62f), // MG Road cross
                    Offset(0.65f, 0.36f) to Offset(0.88f, 0.86f)  // Necklace Rd
                )
                majorRoads.forEach { (s, e) ->
                    val ps = mapPointToPx(s, w, h)
                    val pe = mapPointToPx(e, w, h)
                    drawLine(majorRoadCasing, ps, pe, strokeWidth = 13f * zoomScale, cap = StrokeCap.Round)
                    drawLine(majorRoadFill, ps, pe, strokeWidth = 9f * zoomScale, cap = StrokeCap.Round)
                }

                // Build TWO-COLOR ROUTE paths
                val junctionPx = mapPointToPx(junctionNorm, w, h)
                val scaledIndex = progress * (NormalizedRouteNodes.size - 1)
                val completedEndIdx = scaledIndex.toInt().coerceIn(0, NormalizedRouteNodes.lastIndex)

                // 1. BLUE LINE - Completed Route (Start -> Current Live Location)
                val bluePath = Path().apply {
                    val startPt = mapPointToPx(NormalizedRouteNodes.first(), w, h)
                    moveTo(startPt.x, startPt.y)
                    for (i in 1..completedEndIdx) {
                        val pt = mapPointToPx(NormalizedRouteNodes[i], w, h)
                        lineTo(pt.x, pt.y)
                    }
                    lineTo(junctionPx.x, junctionPx.y)
                }
                // Crisp white border casing around Blue Line
                drawPath(
                    path = bluePath,
                    color = PureWhite,
                    style = Stroke(
                        width = 10.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                // THICK SOLID BLUE LINE
                drawPath(
                    path = bluePath,
                    color = RouteBlueSolid,
                    style = Stroke(
                        width = 6.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // 2. RED LINE - Remaining Route (Current Live Location -> Finish Flag)
                if (progress < 0.999f) {
                    val redPath = Path().apply {
                        moveTo(junctionPx.x, junctionPx.y)
                        for (i in (completedEndIdx + 1) until NormalizedRouteNodes.size) {
                            val pt = mapPointToPx(NormalizedRouteNodes[i], w, h)
                            lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = redPath,
                        color = PureWhite.copy(alpha = 0.85f),
                        style = Stroke(
                            width = 8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    // THICK DASHED RED LINE
                    drawPath(
                        path = redPath,
                        color = RouteRedDashed,
                        style = Stroke(
                            width = 5.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f), 0f)
                        )
                    )
                }

                // Start Pin Base Glow
                val startPx = mapPointToPx(NormalizedRouteNodes.first(), w, h)
                drawCircle(
                    color = EmeraldProgress.copy(alpha = 0.28f),
                    radius = 18.dp.toPx(),
                    center = startPx
                )
                drawCircle(
                    color = PureWhite,
                    radius = 11.dp.toPx(),
                    center = startPx
                )
                drawCircle(
                    color = Color(0xFF16A34A),
                    radius = 8.5.dp.toPx(),
                    center = startPx
                )

                // Finish Checkered Flag Pin
                val finishPx = mapPointToPx(NormalizedRouteNodes.last(), w, h)
                drawCircle(
                    color = RouteRedDashed.copy(alpha = 0.22f),
                    radius = 11.dp.toPx(),
                    center = finishPx
                )
                drawCircle(
                    color = RouteRedDashed,
                    radius = 6.dp.toPx(),
                    center = finishPx
                )
                drawCircle(
                    color = PureWhite,
                    radius = 2.5.dp.toPx(),
                    center = finishPx
                )
                // Flag pole
                val poleBottom = finishPx
                val poleTop = Offset(finishPx.x, finishPx.y - 34.dp.toPx())
                drawLine(
                    color = Color(0xFF2B2B2B),
                    start = poleBottom,
                    end = poleTop,
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Checkered Flag 4x3 squares
                val flagW = 24.dp.toPx()
                val flagH = 16.dp.toPx()
                val cellW = flagW / 4f
                val cellH = flagH / 3f
                val flagLeft = poleTop.x + 1.dp.toPx()
                val flagTop = poleTop.y
                for (row in 0 until 3) {
                    for (col in 0 until 4) {
                        val isBlack = (row + col) % 2 == 0
                        drawRect(
                            color = if (isBlack) Color(0xFF111827) else PureWhite,
                            topLeft = Offset(flagLeft + col * cellW, flagTop + row * cellH),
                            size = Size(cellW, cellH),
                            style = Fill
                        )
                    }
                }
                drawRect(
                    color = Color(0xFF1F2937),
                    topLeft = Offset(flagLeft, flagTop),
                    size = Size(flagW, flagH),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Pulsing Live Location Blue Dot at junction where Blue Line ends & Red Line starts
                drawCircle(
                    color = RouteBlueSolid.copy(alpha = pulseAlpha),
                    radius = (11.dp.toPx() * pulseScale),
                    center = junctionPx
                )
                drawCircle(
                    color = PureWhite,
                    radius = 9.5.dp.toPx(),
                    center = junctionPx
                )
                drawCircle(
                    color = RouteBlueSolid,
                    radius = 6.5.dp.toPx(),
                    center = junctionPx
                )
            }

            // Map Street & Landmark Labels
            val wPx = with(density) { mapW.toPx() }
            val hPx = with(density) { mapH.toPx() }

            @Composable
            fun MapTextLabel(
                text: String,
                norm: Offset,
                color: Color = Color(0xFF3F4E45),
                fontSizeSp: Float = 10.5f,
                bold: Boolean = false
            ) {
                val p = mapPointToPx(norm, wPx, hPx)
                Text(
                    text = text,
                    fontSize = fontSizeSp.sp,
                    fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
                    color = color,
                    modifier = Modifier.offset {
                        IntOffset((p.x - 30.dp.toPx()).roundToInt(), (p.y - 8.dp.toPx()).roundToInt())
                    }
                )
            }

            MapTextLabel("MG Road", Offset(0.14f, 0.27f), Color(0xFF475569))
            MapTextLabel("Raj Bhavan Rd", Offset(0.49f, 0.14f), Color(0xFF475569))
            MapTextLabel("KBR Park", Offset(0.22f, 0.45f), Color(0xFF14532D), 11f, bold = true)
            MapTextLabel("MG Road", Offset(0.41f, 0.34f), Color(0xFF475569))
            MapTextLabel("Banjara Hills", Offset(0.40f, 0.92f), Color(0xFF334155))
            MapTextLabel("Necklace Rd", Offset(0.76f, 0.61f), Color(0xFF475569))
            MapTextLabel("Necklace\nSagar Lake", Offset(0.88f, 0.33f), Color(0xFF0369A1), 10f, bold = true)

            // Start Pin Floating Icon & Label ("Start • 0.0 km")
            val startPxPos = mapPointToPx(NormalizedRouteNodes.first(), wPx, hPx)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.offset {
                    IntOffset(
                        (startPxPos.x - 12.dp.toPx()).roundToInt(),
                        (startPxPos.y - 12.dp.toPx()).roundToInt()
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = "Start 0.0 km",
                    tint = PureWhite,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(start = 2.dp, top = 2.dp)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ForestGreenDeep.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "Start \u2022 0.0 km",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = LimeAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Live Location Floating Pill above Junction
            val livePx = mapPointToPx(junctionNorm, wPx, hPx)
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.95f),
                shadowElevation = 3.dp,
                border = BorderStroke(0.8.dp, RouteBlueSoft),
                modifier = Modifier.offset {
                    IntOffset(
                        (livePx.x - 42.dp.toPx()).roundToInt(),
                        (livePx.y - 38.dp.toPx()).roundToInt()
                    )
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(RouteBlueSolid)
                    )
                    Text(
                        text = "Live Location",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkPrimary
                    )
                }
            }

            // Male Walker Marker ("You") on Blue Completed Line
            val youPx = mapPointToPx(youNorm, wPx, hPx)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset {
                    IntOffset(
                        (youPx.x - 22.dp.toPx()).roundToInt(),
                        (youPx.y - 46.dp.toPx()).roundToInt()
                    )
                }
            ) {
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(2.dp, ForestGreenPrimary),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(34.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                        contentDescription = "You walking on route",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ForestGreenDeep
                ) {
                    Text(
                        text = "You",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }

            // Female Walker Marker ("Priya • 120 m") near Red Remaining Line
            val priyaPx = mapPointToPx(priyaNorm, wPx, hPx)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset {
                    IntOffset(
                        (priyaPx.x - 42.dp.toPx()).roundToInt(),
                        (priyaPx.y - 44.dp.toPx()).roundToInt()
                    )
                }
            ) {
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(2.dp, PureWhite),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(34.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_priya_avatar_1797412124877),
                        contentDescription = "Priya walking partner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ForestGreenDeep
                ) {
                    Text(
                        text = if (session.routeReachedFinish) "Priya \u2022 Finish!" else "Priya \u2022 ${session.priyaAheadMeters} m",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }

            // Top-Left Hyderabad Coordinate Card Overlay
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "MG Road, Hyderabad",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "GPS \u2022 %.4f\u00B0 N, %.4f\u00B0 E",
                                liveCoord.first,
                                liveCoord.second
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InkSecondary
                        )
                    }
                }
            }

            // Top-Right North Compass Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Navigation,
                        contentDescription = "North compass",
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "N",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }
            }

            // Bottom-Left Two-Color Legend Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .testTag("map_route_legend")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(RouteBlueSolid)
                        )
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Canvas(modifier = Modifier.width(20.dp).height(4.dp)) {
                            drawLine(
                                color = RouteRedDashed,
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = 3.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                                cap = StrokeCap.Round
                            )
                        }
                        Text(
                            text = "Remaining Route",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                }
            }

            // Bottom-Right Map Controls: Recenter + Zoom In/Out (48.dp touch targets)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Surface(
                    onClick = {
                        zoomScale = 1.0f
                        panOffset = 0f
                        panOffsetY = 0f
                        onMapZoomNotice("Centered on Hyderabad live GPS route")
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
                            contentDescription = "Recenter map",
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite.copy(alpha = 0.96f),
                    shadowElevation = 4.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    zoomScale = (zoomScale + 0.25f).coerceAtMost(1.85f)
                                }
                                .testTag("map_zoom_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Zoom in map",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        HorizontalDivider(modifier = Modifier.width(26.dp), color = Color(0xFFE5E7EB))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    zoomScale = (zoomScale - 0.25f).coerceAtLeast(1.0f)
                                    if (zoomScale <= 1.02f) {
                                        panOffset = 0f
                                        panOffsetY = 0f
                                    }
                                }
                                .testTag("map_zoom_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Zoom out map",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalkRunModeSelectorRow(
    selectedMode: GpsWalkMode,
    onSelectMode: (GpsWalkMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ModeOptionCard(
            title = "Walk",
            subtitle = "Casual \u2022 5 km/h",
            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
            selected = selectedMode == GpsWalkMode.WALK,
            onClick = { onSelectMode(GpsWalkMode.WALK) },
            modifier = Modifier
                .weight(1f)
                .testTag("mode_walk_card")
        )
        ModeOptionCard(
            title = "Run",
            subtitle = "Fast \u2022 9 km/h",
            icon = Icons.AutoMirrored.Rounded.DirectionsRun,
            selected = selectedMode == GpsWalkMode.RUN,
            onClick = { onSelectMode(GpsWalkMode.RUN) },
            modifier = Modifier
                .weight(1f)
                .testTag("mode_run_card")
        )
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = if (selected) null else BorderStroke(1.dp, Color(0xFFE2ECE6)),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = modifier.height(58.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (selected) {
                        Brush.horizontalGradient(listOf(ForestGreenDeep, ForestGreenPrimary))
                    } else {
                        Brush.horizontalGradient(listOf(PureWhite, PureWhite))
                    }
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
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
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (selected) PureWhite else ForestGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (selected) PureWhite else InkPrimary
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = if (selected) LimeAccent else InkSecondary,
                            maxLines = 1
                        )
                    }
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = LimeAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WalkingTrackStatsGrid(session: LiveGpsSessionState) {
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }
    val hrs = session.elapsedSeconds / 3600
    val mins = (session.elapsedSeconds % 3600) / 60
    val secs = session.elapsedSeconds % 60
    val timeText = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Row 1: Time | 2.10 KM Distance (done/left pills) | 5.2 km/h Speed
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatGridCard(
                icon = Icons.Rounded.Timer,
                iconTint = EmeraldProgress,
                value = timeText,
                label = "Time",
                modifier = Modifier.weight(1f)
            )
            DistanceBreakdownStatCard(
                totalKm = session.targetDistanceKm,
                completedKm = session.completedKm,
                remainingKm = session.remainingKm,
                modifier = Modifier.weight(1.18f)
            )
            StatGridCard(
                icon = Icons.Rounded.Speed,
                iconTint = EmeraldProgress,
                value = String.format(Locale.US, "%.1f", session.speedKmHr),
                label = "km/h Speed",
                modifier = Modifier.weight(0.95f)
            )
        }

        // Row 2: Steps | Kcal Burned | BPM Heart Rate
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatGridCard(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                iconTint = Color(0xFF16A34A),
                value = numberFmt.format(session.stepsCount),
                label = "Steps",
                modifier = Modifier.weight(1f)
            )
            StatGridCard(
                icon = Icons.Rounded.LocalFireDepartment,
                iconTint = RefOrange,
                value = "${session.caloriesKcal}",
                label = "Kcal Burned",
                modifier = Modifier.weight(1f)
            )
            StatGridCard(
                icon = Icons.Rounded.Favorite,
                iconTint = RefCoralRed,
                value = "${session.heartRateBpm}",
                label = "BPM Heart Rate",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatGridCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFE7EFEA)),
        shadowElevation = 2.dp,
        modifier = modifier.height(74.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = InkPrimary,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DistanceBreakdownStatCard(
    totalKm: Float,
    completedKm: Float,
    remainingKm: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFE7EFEA)),
        shadowElevation = 2.dp,
        modifier = modifier.height(74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Distance",
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = String.format(Locale.US, "%.2f", totalKm),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        ),
                        color = InkPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "KM Distance",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = InkMuted,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RouteBlueSoft,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.2f km done", completedKm),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = RouteBlueInk,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RouteRedSoft,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.2f km left", remainingKm),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = RouteRedInk,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WalkingTrackPaceGraphCard(
    paceLabel: String,
    paceSamples: List<Float>,
    elapsedSeconds: Int
) {
    val samples = remember(paceSamples) {
        if (paceSamples.size >= 4) paceSamples else listOf(7.8f, 7.2f, 7.0f, 7.4f, 6.8f, 6.5f, 7.0f, 7.2f)
    }
    val totalMin = (elapsedSeconds / 60).coerceAtLeast(25)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFE7EFEA)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pace_graph_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pace (min/km)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = paceLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF16A34A)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = EmeraldProgress,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                val w = size.width
                val h = size.height
                val minVal = (samples.minOrNull() ?: 6f) - 1.2f
                val maxVal = (samples.maxOrNull() ?: 8f) + 1.0f
                val range = (maxVal - minVal).coerceAtLeast(1f)

                val points = samples.mapIndexed { idx, value ->
                    val x = if (samples.size == 1) w else (idx.toFloat() / (samples.size - 1)) * w
                    // Lower min/km means faster pace (higher on chart)
                    val norm = ((maxVal - value) / range).coerceIn(0.15f, 0.9f)
                    val y = h - norm * h
                    Offset(x, y)
                }

                // Subtle horizontal baseline
                drawLine(
                    color = Color(0xFFE5ECE8),
                    start = Offset(0f, h),
                    end = Offset(w, h),
                    strokeWidth = 1.dp.toPx()
                )

                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.lastIndex) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(points.last().x, h)
                    lineTo(points.first().x, h)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF4ADE80).copy(alpha = 0.55f),
                            Color(0xFFA8E063).copy(alpha = 0.12f)
                        )
                    )
                )

                drawPath(
                    path = strokePath,
                    color = Color(0xFF22C55E),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                val endPt = points.last()
                drawCircle(
                    color = EmeraldProgress.copy(alpha = 0.25f),
                    radius = 9.dp.toPx(),
                    center = endPt
                )
                drawCircle(
                    color = PureWhite,
                    radius = 5.5.dp.toPx(),
                    center = endPt
                )
                drawCircle(
                    color = Color(0xFF16A34A),
                    radius = 3.5.dp.toPx(),
                    center = endPt
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0 min", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = InkMuted)
                Text("${(totalMin * 0.4f).roundToInt()} min", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = InkMuted)
                Text("${(totalMin * 0.8f).roundToInt()} min", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = InkMuted)
                Text("$totalMin min", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = InkMuted)
            }
        }
    }
}

@Composable
fun WalkingTogetherPartnerCard(
    routeReachedFinish: Boolean
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFE7EFEA)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("walking_together_card")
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
                Box(modifier = Modifier.width(56.dp).height(38.dp)) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(2.dp, PureWhite),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(34.dp)
                            .align(Alignment.CenterStart)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                            contentDescription = "Ramesh avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(2.dp, PureWhite),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(34.dp)
                            .align(Alignment.CenterEnd)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_priya_avatar_1797412124877),
                            contentDescription = "Priya avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    }
                }

                Column {
                    Text(
                        text = "Walking Together",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = if (routeReachedFinish) "You & Priya \u2022 Route Complete!" else "You & Priya \u2022 Keep Going!",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF8E1),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "120",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF92400E)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = RefGold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF3CC),
                    border = BorderStroke(1.dp, RefGold)
                ) {
                    Text(
                        text = "120 Coins",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WalkCompletedRewardBanner(
    savedToFirebase: Boolean,
    onStartFreshWalk: () -> Unit,
    onShareReward: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(2.dp, LimeBright),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("walk_completed_reward_banner")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Walk Completed",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Walk Completed! +120 Coins",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                    Text(
                        text = if (savedToFirebase) {
                            "100% route reached Necklace Sagar Lake \u2022 Synced to Firebase"
                        } else {
                            "100% route reached Necklace Sagar Lake \u2022 +120 Coins added"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onShareReward,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreenPrimary,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Share +5 Coins", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = onStartFreshWalk,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Walk Again", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun WalkingTrackActionButtons(
    isTracking: Boolean,
    isPaused: Boolean,
    onPauseOrResume: () -> Unit,
    onStop: () -> Unit,
    onStartWalk: () -> Unit,
    onStartRun: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Row 1: Pause (Dark Green) | Stop (Lime Green)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onPauseOrResume,
                shape = RoundedCornerShape(14.dp),
                color = ForestGreenPrimary,
                border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.35f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("gps_pause_resume_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isTracking && isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isTracking && isPaused) "Resume" else "Pause",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isTracking && isPaused) "Resume" else "Pause",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                }
            }

            Surface(
                onClick = onStop,
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("gps_stop_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(LimeAccent, Color(0xFF7FD13B)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "Stop",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Stop",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ForestGreenDeep
                        )
                    }
                }
            }
        }

        // Row 2: Start Walk -> (Lime Green) | Start Run -> (Dark Green)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onStartWalk,
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("gps_start_walk_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(LimeAccent, Color(0xFF7FD13B)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Start Walk",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ForestGreenDeep
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = onStartRun,
                shape = RoundedCornerShape(14.dp),
                color = ForestGreenDeep,
                border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("gps_start_run_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Start Run",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WalkingTrackBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onInsuranceClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color(0xFFE4ECE7))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WalkingNavTab(
                label = "Home",
                icon = Icons.Rounded.Home,
                selected = false,
                onClick = onHomeClick
            )
            WalkingNavTab(
                label = "Activity",
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                selected = true,
                onClick = onActivityClick
            )
            WalkingNavTab(
                label = "Rewards",
                icon = Icons.Rounded.CardGiftcard,
                selected = false,
                onClick = onRewardsClick
            )
            WalkingNavTab(
                label = "Insurance",
                icon = Icons.Rounded.Shield,
                selected = false,
                onClick = onInsuranceClick
            )
            WalkingNavTab(
                label = "Profile",
                icon = Icons.Rounded.AccountCircle,
                selected = false,
                onClick = onProfileClick
            )
        }
    }
}

@Composable
private fun WalkingNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("walking_track_nav_${label.lowercase()}")
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) ForestGreenPrimary else InkSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            ),
            color = if (selected) ForestGreenPrimary else InkSecondary
        )
        if (selected) {
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(EmeraldProgress)
            )
        }
    }
}
