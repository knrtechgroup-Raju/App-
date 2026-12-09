package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.GpsPoint
import com.example.data.GpsWalkMode
import com.example.data.LiveGpsSessionState
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import com.example.ui.components.NativeTileMapView
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefCanvasBg
import com.example.ui.theme.RefGreen
import com.example.ui.theme.RefGreenDark
import com.example.ui.theme.RefGreenSoft
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.Locale

private val MapBlueDot = Color(0xFF0284C7)
private val MapStandardBg = Color(0xFFEAF4EC)
private val MapSatelliteBg = Color(0xFF102027)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveGpsTrackerScreen(
    session: LiveGpsSessionState,
    strings: LocalizedStrings,
    onStartWalk: () -> Unit,
    onStartRun: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSimulateStep: () -> Unit,
    onStop: () -> Unit,
    onShareSummarySocial: () -> Unit,
    onDismissSummary: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var isSatelliteMode by remember { mutableStateOf(true) }
    var isControlsLocked by remember { mutableStateOf(false) }

    val hasValidMapsKey = remember {
        val key = BuildConfig.MAPS_API_KEY
        key.isNotBlank() && key != "MAPS_API_KEY_DEFAULT_VALUE"
    }
    var hasLocationPermission by remember {
        mutableStateOf(SafetyLocationHelper.hasLocationPermission(context))
    }
    var liveDeviceCoords by remember {
        mutableStateOf(SafetyLocationHelper.resolveCurrentCoordinates(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        hasLocationPermission = SafetyLocationHelper.hasLocationPermission(context)
    }

    @SuppressLint("MissingPermission")
    LaunchedEffect(hasLocationPermission) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            val client = LocationServices.getFusedLocationProviderClient(context)
            runCatching {
                client.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        liveDeviceCoords = loc.latitude to loc.longitude
                    }
                }
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            liveDeviceCoords = loc.latitude to loc.longitude
                        }
                    }
            }
        }
    }

    val currentCoords = remember(session.routePoints, liveDeviceCoords) {
        session.routePoints.lastOrNull()?.let { it.latitude to it.longitude } ?: liveDeviceCoords
    }

    Scaffold(
        containerColor = RefCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onOpenDrawer,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Walking",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = RefGreenSoft,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, RefGreen.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "GPS •••",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RefGreenDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            SafetyLocationHelper.openGoogleMaps(
                                context = context,
                                latitude = currentCoords.first,
                                longitude = currentCoords.second
                            )
                        },
                        shape = CircleShape,
                        color = RefBlueSoft,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("topbar_open_google_maps_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Map, contentDescription = "Open in Google Maps", tint = RefBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RefCanvasBg)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Main Map Card: Native GoogleMap Compose (when MAPS_API_KEY set) OR Crash-Free Satellite Canvas
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSatelliteMode) MapSatelliteBg else MapStandardBg
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val effectivePoints = session.routePoints.ifEmpty {
                            listOf(GpsPoint(currentCoords.first, currentCoords.second))
                        }
                        if (hasValidMapsKey) {
                            RealGoogleMapView(
                                points = effectivePoints,
                                fallbackCoords = currentCoords,
                                mode = session.mode,
                                isSatellite = isSatelliteMode,
                                hasLocationPermission = hasLocationPermission,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 86.dp)
                                    .testTag("google_map_sdk_view")
                            )
                        } else {
                            NativeTileMapView(
                                points = effectivePoints,
                                fallbackCoords = currentCoords,
                                mode = session.mode,
                                isTracking = session.isTracking,
                                isPaused = session.isPaused,
                                isSatellite = isSatelliteMode,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 86.dp)
                                    .testTag("live_gps_map_canvas")
                            )
                        }

                        // Top Overlay: GPS Status Badge (Top-Left) & Satellite/Standard Toggle (Top-Right)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(50),
                                shadowElevation = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    session.isPaused -> SurakshaOrange
                                                    session.isTracking -> SurakshaGreen
                                                    else -> MapBlueDot
                                                }
                                            )
                                    )
                                    Text(
                                        text = when {
                                            session.isPaused -> "PAUSED"
                                            session.isTracking -> "LIVE • ${session.mode.label.uppercase()}"
                                            isSatelliteMode -> "SATELLITE"
                                            else -> "STANDARD"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SurakshaGreenDark
                                    )
                                }
                            }

                            Button(
                                onClick = { isSatelliteMode = !isSatelliteMode },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSatelliteMode) SurakshaOrange else PureWhite,
                                    contentColor = if (isSatelliteMode) PureWhite else SurakshaGreenDark
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("toggle_satellite_button")
                            ) {
                                Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isSatelliteMode) "Satellite ON" else "Standard Map",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Open in Google Maps Floating Action Pill (above bottom sheet)
                        Surface(
                            onClick = {
                                SafetyLocationHelper.openGoogleMaps(
                                    context = context,
                                    latitude = currentCoords.first,
                                    longitude = currentCoords.second
                                )
                            },
                            color = PureWhite.copy(alpha = 0.95f),
                            shape = RoundedCornerShape(50),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 12.dp, bottom = 104.dp)
                                .testTag("open_google_maps_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.OpenInNew,
                                    contentDescription = "Open in Google Maps",
                                    tint = MapBlueDot,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Google Maps",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MapBlueDot
                                )
                            }
                        }

                        // Coordinates & Status pill on Bottom-Left above distance panel
                        Surface(
                            color = PureWhite.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, bottom = 104.dp)
                        ) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.4f, %.4f",
                                    currentCoords.first,
                                    currentCoords.second
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SurakshaGreenDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }

                        // Bottom Distance & Progress Overlay
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(PureWhite.copy(alpha = 0.97f))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.2f", session.distanceKm),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("gps_distance_text")
                                    )
                                    Text(
                                        text = "Km",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Text(
                                    text = "${session.stepsCount} Steps • ${session.gpsStatusText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SurakshaGreenDark
                                )
                            }

                            val progressFraction = (session.distanceKm / 5.0f).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (session.mode == GpsWalkMode.RUN) SurakshaOrange else RefBlue,
                                trackColor = RefBlueSoft
                            )
                        }
                    }
                }

                if (!hasValidMapsKey) {
                    Surface(
                        color = SurakshaGreenSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurakshaGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, tint = SurakshaGreenDark, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Google Maps SDK enabled! Add MAPS_API_KEY in AI Studio Secrets for Google Maps tiles, or tap 'Google Maps' above anytime.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SurakshaGreenDark
                            )
                        }
                    }
                }

                // Three Metrics Tile Row (Time, Speed KM/hr, Kcal)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GpsStatCard(
                        value = formatMinutesSeconds(session.elapsedSeconds),
                        label = "Time",
                        icon = Icons.Rounded.Timer,
                        accent = SurakshaGreen,
                        modifier = Modifier.weight(1f)
                    )
                    GpsStatCard(
                        value = String.format(Locale.US, "%.1f", session.speedKmHr),
                        label = "KM/hr",
                        icon = Icons.Rounded.Speed,
                        accent = SurakshaOrange,
                        modifier = Modifier.weight(1f)
                    )
                    GpsStatCard(
                        value = "${session.caloriesKcal}",
                        label = "Kcal",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = Color(0xFFE53935),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Start Walk / Start Run OR Active Session Controls
                if (!session.isTracking) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartWalk,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("start_gps_walk_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RefBlue, contentColor = PureWhite)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Walk", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        Button(
                            onClick = onStartRun,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("start_gps_run_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Run", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    isControlsLocked = !isControlsLocked
                                    Toast.makeText(
                                        context,
                                        if (isControlsLocked) "Controls Locked" else "Controls Unlocked",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(if (isControlsLocked) SurakshaOrange.copy(alpha = 0.2f) else SurakshaGreenSoft, CircleShape)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Lock controls", tint = SurakshaGreenDark)
                            }

                            Button(
                                onClick = {
                                    if (!isControlsLocked) {
                                        if (session.isPaused) onResume() else onPause()
                                    }
                                },
                                enabled = !isControlsLocked,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .padding(horizontal = 10.dp)
                                    .testTag("pause_resume_gps_button"),
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (session.isPaused) SurakshaGreen else SurakshaOrange,
                                    contentColor = PureWhite
                                )
                            ) {
                                Icon(
                                    imageVector = if (session.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (session.isPaused) "Resume" else "Pause",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            IconButton(
                                onClick = { if (!isControlsLocked) onStop() },
                                enabled = !isControlsLocked,
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(Color(0xFFFFEBEE), CircleShape)
                                    .testTag("stop_gps_button")
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Stop & Save", tint = Color(0xFFD32F2F))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val mapLink = "https://maps.google.com/?q=${currentCoords.first},${currentCoords.second}"
                                val shareText = String.format(
                                    Locale.US,
                                    "Walk & Suraksha Live Track!\nDistance: %.2f KM\nTime: %s\nCalories: %d Kcal\nLive GPS Location: %s",
                                    session.distanceKm,
                                    formatMinutesSeconds(session.elapsedSeconds),
                                    session.caloriesKcal,
                                    mapLink
                                )
                                SafetyLocationHelper.launchWhatsAppOrShare(context, shareText, "Share Live Walking Track")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("share_live_track_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share Live Walking Track on WhatsApp", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }

                        if (!session.isPaused) {
                            OutlinedButton(
                                onClick = onSimulateStep,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("simulate_gps_step_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SurakshaGreen)
                            ) {
                                Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, tint = SurakshaGreenDark, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+Track Route Point (GPS Test)", color = SurakshaGreenDark)
                            }
                        }
                    }
                }

                // Final Summary Card after stopping session
                val summary = session.summary
                AnimatedVisibility(visible = summary != null) {
                    if (summary != null) {
                        val summaryLine = String.format(
                            Locale.US,
                            "Today %s: %.2f KM, %d Min, %d Kcal, %d Steps, +%d Coins",
                            summary.mode.label,
                            summary.distanceKm,
                            summary.durationMinutes,
                            summary.caloriesKcal,
                            summary.steps,
                            summary.earnedCoins
                        )
                        val shareMessage = "$summaryLine — Walk & Suraksha lo mee health & family safety track cheyandi!"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SurakshaGreen)
                                    Text(
                                        text = "Walk Completed Successfully!",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SurakshaGreenDark
                                    )
                                }

                                if (hasValidMapsKey) {
                                    RealGoogleMapView(
                                        points = summary.routePoints,
                                        fallbackCoords = currentCoords,
                                        mode = summary.mode,
                                        isSatellite = isSatelliteMode,
                                        hasLocationPermission = hasLocationPermission,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                } else {
                                    NativeTileMapView(
                                        points = summary.routePoints,
                                        fallbackCoords = currentCoords,
                                        mode = summary.mode,
                                        isTracking = false,
                                        isPaused = false,
                                        isSatellite = isSatelliteMode,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                }

                                Surface(
                                    color = SurakshaGreenSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = summaryLine,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SurakshaGreenDark,
                                        modifier = Modifier
                                            .padding(14.dp)
                                            .testTag("gps_summary_text")
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            SafetyLocationHelper.launchSocialShare(context, shareMessage, "com.whatsapp", "Share on WhatsApp")
                                            onShareSummarySocial()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                                    ) {
                                        Text("WhatsApp (+5)", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Button(
                                        onClick = {
                                            SafetyLocationHelper.launchSocialShare(context, shareMessage, "com.facebook.katana", "Share on Facebook")
                                            onShareSummarySocial()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MapBlueDot, contentColor = PureWhite)
                                    ) {
                                        Text("Facebook", style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                OutlinedButton(
                                    onClick = onDismissSummary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    border = BorderStroke(1.dp, SurakshaGreen)
                                ) {
                                    Text("Done & Claim Rewards", color = SurakshaGreenDark)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RealGoogleMapView(
    points: List<GpsPoint>,
    fallbackCoords: Pair<Double, Double>,
    mode: GpsWalkMode,
    isSatellite: Boolean,
    hasLocationPermission: Boolean,
    modifier: Modifier = Modifier
) {
    val latLngs = remember(points, fallbackCoords) {
        if (points.isNotEmpty()) {
            points.map { LatLng(it.latitude, it.longitude) }
        } else {
            listOf(LatLng(fallbackCoords.first, fallbackCoords.second))
        }
    }
    val currentLatLng = latLngs.last()
    val startLatLng = latLngs.first()

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLatLng, 16.5f)
    }

    LaunchedEffect(currentLatLng) {
        cameraPositionState.animate(
            update = CameraUpdateFactory.newLatLngZoom(currentLatLng, 16.5f),
            durationMs = 600
        )
    }

    val routeColor = if (mode == GpsWalkMode.RUN) SurakshaOrange else SurakshaGreen

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            mapType = if (isSatellite) MapType.HYBRID else MapType.NORMAL,
            isMyLocationEnabled = hasLocationPermission
        ),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = false,
            myLocationButtonEnabled = hasLocationPermission,
            compassEnabled = true
        )
    ) {
        if (latLngs.size >= 2) {
            Polyline(
                points = latLngs,
                color = routeColor,
                width = 14f
            )
            Marker(
                state = MarkerState(position = startLatLng),
                title = "Start Point",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
            )
        }
        Marker(
            state = MarkerState(position = currentLatLng),
            title = "Live Position",
            snippet = "${mode.label} • Active",
            icon = BitmapDescriptorFactory.defaultMarker(
                if (mode == GpsWalkMode.RUN) BitmapDescriptorFactory.HUE_ORANGE else BitmapDescriptorFactory.HUE_AZURE
            )
        )
    }
}

@Composable
private fun GpsStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatMinutesSeconds(totalSec: Int): String {
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
