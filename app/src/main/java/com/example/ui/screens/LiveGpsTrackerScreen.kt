package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.ComputedRouteResult
import com.example.data.GooglePlaceItem
import com.example.data.GooglePlacesAndRoutesService
import com.example.data.GpsPoint
import com.example.data.GpsWalkMode
import com.example.data.LiveGpsSessionState
import com.example.data.LocalizedStrings
import com.example.data.PlacePinMarker
import com.example.data.PlaceQuickCategory
import com.example.data.RouteTravelMode
import com.example.data.SafetyLocationHelper
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.components.LeafletOsmMapView
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueBorder
import com.example.ui.theme.RefBlueDark
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefGreen
import com.example.ui.theme.RefGreenDark
import com.example.ui.theme.RefGreenSoft
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText
import androidx.compose.runtime.DisposableEffect
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val MapBlueDot = Color(0xFF0284C7)
private val MapStandardBg = Color(0xFFEAF4EC)
private val MapSatelliteBg = Color(0xFF102027)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveGpsTrackerScreen(
    session: LiveGpsSessionState,
    strings: LocalizedStrings,
    primaryContactPhone: String? = null,
    onWebViewLocationUpdate: (Double, Double, Float) -> Unit = { _, _, _ -> },
    onStartWalk: () -> Unit,
    onStartRun: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSimulateStep: () -> Unit,
    onStop: () -> Unit,
    onShareSummarySocial: () -> Unit,
    onDismissSummary: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSatelliteMode by remember { mutableStateOf(false) }
    var isControlsLocked by remember { mutableStateOf(false) }
    var showMusicDialog by remember { mutableStateOf(false) }
    var currentSongTitle by remember { mutableStateOf("Telugu Workout & Walking Beats") }
    var isMusicPlaying by remember { mutableStateOf(false) }

    // Google Places API & Google Routes API State
    var placeSearchQuery by remember { mutableStateOf("") }
    var selectedPlaceCategory by remember { mutableStateOf<PlaceQuickCategory?>(null) }
    var selectedTravelMode by remember { mutableStateOf(RouteTravelMode.WALK) }
    var isPlacesLoading by remember { mutableStateOf(false) }
    var isRouteLoading by remember { mutableStateOf(false) }
    var discoveredPlaces by remember { mutableStateOf<List<GooglePlaceItem>>(emptyList()) }
    var placesSourceLabel by remember { mutableStateOf<String?>(null) }
    var activeComputedRoute by remember { mutableStateOf<ComputedRouteResult?>(null) }
    var selectedDestinationPlace by remember { mutableStateOf<GooglePlaceItem?>(null) }

    var hasLocationPermission by remember {
        mutableStateOf(SafetyLocationHelper.hasLocationPermission(context))
    }
    var geoPermissionDenied by remember { mutableStateOf(false) }
    var liveDeviceCoords by remember {
        mutableStateOf(SafetyLocationHelper.resolveCurrentCoordinates(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            SafetyLocationHelper.hasLocationPermission(context)
        hasLocationPermission = granted
        geoPermissionDenied = !granted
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
            geoPermissionDenied = false
            val client = LocationServices.getFusedLocationProviderClient(context)
            runCatching {
                client.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null && SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                        SafetyLocationHelper.updateFreshCoordinates(loc.latitude, loc.longitude)
                        liveDeviceCoords = loc.latitude to loc.longitude
                    }
                }
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { loc ->
                        if (loc != null && SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                            SafetyLocationHelper.updateFreshCoordinates(loc.latitude, loc.longitude)
                            liveDeviceCoords = loc.latitude to loc.longitude
                        }
                    }
            }
        }
    }

    @SuppressLint("MissingPermission")
    DisposableEffect(hasLocationPermission) {
        if (!hasLocationPermission) return@DisposableEffect onDispose {}
        val client = LocationServices.getFusedLocationProviderClient(context)
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateIntervalMillis(1500L)
            .setMaxUpdates(15)
            .build()
        val cb = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val best = result.locations
                    .filter { SafetyLocationHelper.isValidIndianCoordinate(it.latitude, it.longitude) }
                    .minByOrNull { it.accuracy }
                if (best != null) {
                    SafetyLocationHelper.updateFreshCoordinates(best.latitude, best.longitude)
                    liveDeviceCoords = best.latitude to best.longitude
                }
            }
        }
        runCatching { client.requestLocationUpdates(req, cb, Looper.getMainLooper()) }
        onDispose { runCatching { client.removeLocationUpdates(cb) } }
    }

    val currentCoords = remember(session.routePoints, liveDeviceCoords) {
        session.routePoints.lastOrNull()?.let { it.latitude to it.longitude } ?: liveDeviceCoords
    }

    val previewWalkedPoints = remember(currentCoords, session.routePoints) {
        if (session.routePoints.size >= 2) {
            session.routePoints
        } else {
            val lat = currentCoords.first
            val lng = currentCoords.second
            listOf(
                GpsPoint(lat - 0.0022, lng - 0.0024),
                GpsPoint(lat - 0.0012, lng - 0.0013),
                GpsPoint(lat - 0.0004, lng - 0.0005),
                GpsPoint(lat, lng)
            )
        }
    }

    val previewPlannedPoints = remember(currentCoords, activeComputedRoute, session.routePoints) {
        val computed = activeComputedRoute?.points
        if (!computed.isNullOrEmpty()) {
            computed
        } else {
            val anchor = previewWalkedPoints.lastOrNull() ?: GpsPoint(currentCoords.first, currentCoords.second)
            listOf(
                anchor,
                GpsPoint(anchor.latitude + 0.0007, anchor.longitude + 0.0011),
                GpsPoint(anchor.latitude + 0.0017, anchor.longitude + 0.0020),
                GpsPoint(anchor.latitude + 0.0028, anchor.longitude + 0.0018)
            )
        }
    }

    val walkPalette = WalkTheme.colors
    Scaffold(
        containerColor = walkPalette.canvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(walkPalette.heroTop, walkPalette.heroMid, walkPalette.heroBottom)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                    modifier = Modifier.size(42.dp)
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

                Text(
                    text = if (session.isTracking && session.mode == GpsWalkMode.RUN) {
                        "Running Tracker"
                    } else {
                        "Walking Tracker"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    onClick = { onNavigate(AppDestination.Settings) },
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("tracker_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.LiveGpsTracker,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(walkPalette.canvasBg)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Map Card: Green walking path, Blue route line, Blue Start dot, Finish Flag
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSatelliteMode) MapSatelliteBg else Color(0xFFF3EFE6)
                    ),
                    border = BorderStroke(1.dp, walkPalette.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val mapPlacePins = remember(discoveredPlaces, selectedDestinationPlace) {
                            discoveredPlaces.map { p ->
                                PlacePinMarker(
                                    id = p.id,
                                    name = p.name,
                                    subtitle = p.categoryLabel,
                                    latitude = p.latitude,
                                    longitude = p.longitude,
                                    isSelectedDestination = selectedDestinationPlace?.id == p.id
                                )
                            }
                        }

                        LeafletOsmMapView(
                            centerLat = currentCoords.first,
                            centerLng = currentCoords.second,
                            defaultZoom = SafetyLocationHelper.KOTHAGUDEM_ZOOM,
                            routePoints = previewWalkedPoints,
                            plannedRoutePoints = previewPlannedPoints,
                            placeMarkers = mapPlacePins,
                            isTracking = session.isTracking,
                            isPaused = session.isPaused,
                            isSatellite = isSatelliteMode,
                            hasLocationPermission = hasLocationPermission,
                            enableWatchPosition = true,
                            autoFollowUser = session.isTracking && activeComputedRoute == null,
                            onLiveLocationUpdate = { lat, lng, acc ->
                                liveDeviceCoords = lat to lng
                                onWebViewLocationUpdate(lat, lng, acc)
                            },
                            onLocationPermissionDenied = {
                                geoPermissionDenied = true
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("live_gps_leaflet_map")
                        )

                        // Top Overlay: Drawer + LIVE/GPS Pill (Left) & Satellite/OSM Toggle (Right)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    onClick = onOpenDrawer,
                                    color = PureWhite.copy(alpha = 0.94f),
                                    shape = CircleShape,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Menu,
                                            contentDescription = "Open menu",
                                            tint = ForestGreenDeep,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Surface(
                                    color = PureWhite.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(50),
                                    shadowElevation = 3.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                                else -> "LIVE ROUTE"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ForestGreenDeep
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { isSatelliteMode = !isSatelliteMode },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSatelliteMode) SurakshaOrange else PureWhite,
                                    contentColor = if (isSatelliteMode) PureWhite else ForestGreenDeep
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("toggle_satellite_button")
                            ) {
                                Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isSatelliteMode) "Satellite" else "Map",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Compact Route Legend Pill (Bottom-Left): Blue Dot Start -> Green Path -> Blue Line -> Finish Flag
                        Surface(
                            color = PureWhite.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(50),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 10.dp, bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MapBlueDot)
                                )
                                Text(
                                    text = "Start",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(SurakshaGreen)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(MapBlueDot)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = "Finish",
                                    tint = InkPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Finish",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkPrimary
                                )
                            }
                        }

                        // Open in OpenStreetMap Pill (Bottom-Right beside Recenter button)
                        Surface(
                            onClick = {
                                SafetyLocationHelper.openOpenStreetMap(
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
                                .padding(end = 66.dp, bottom = 14.dp)
                                .testTag("open_osm_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.OpenInNew,
                                    contentDescription = "Open in OpenStreetMap",
                                    tint = MapBlueDot,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "OSM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MapBlueDot
                                )
                            }
                        }
                    }
                }

                if (!hasLocationPermission || geoPermissionDenied) {
                    Surface(
                        color = SurakshaOrangeSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurakshaOrangeBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_permission_denied_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Map, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Location allow cheyandi (Showing Bhadradri Kothagudem map)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                            }
                            Button(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Allow", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // White Premium Card Sheet: Time / KM / km/h Speed + Dark Green Pause & Light Green Stop + Pace Graph
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 3 Clean Metric Tiles: 0:25:18 Time | 2.1 KM | 5.2 km/h Speed
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GpsStatCard(
                                value = formatHoursMinutesSeconds(session.elapsedSeconds),
                                label = "Time",
                                icon = Icons.Rounded.Timer,
                                accent = ForestGreenPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            GpsStatCard(
                                value = String.format(Locale.US, "%.1f", session.distanceKm),
                                label = "KM",
                                icon = Icons.Rounded.LocationOn,
                                accent = ForestGreenPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            GpsStatCard(
                                value = String.format(Locale.US, "%.1f", session.speedKmHr),
                                label = "km/h Speed",
                                icon = Icons.Rounded.Speed,
                                accent = ForestGreenPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Action Buttons Row: Dark Green Pause/Start Walk & Light Green Stop/Start Run
                        if (!session.isTracking) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    onClick = onStartWalk,
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.Transparent,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.horizontalGradient(listOf(ForestGreenDeep, ForestGreenPrimary)))
                                        .testTag("start_gps_walk_button")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Start Walk",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onStartRun,
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.Transparent,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.horizontalGradient(listOf(LimeBright, LimeAccent)))
                                        .testTag("start_gps_run_button")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                                            contentDescription = null,
                                            tint = LimeDeepInk,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Start Run",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = LimeDeepInk
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        if (!isControlsLocked) {
                                            if (session.isPaused) onResume() else onPause()
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.Transparent,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            if (session.isPaused) {
                                                Brush.horizontalGradient(listOf(LimeBright, LimeAccent))
                                            } else {
                                                Brush.horizontalGradient(listOf(ForestGreenDeep, ForestGreenPrimary))
                                            }
                                        )
                                        .testTag("pause_resume_gps_button")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (session.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                            contentDescription = null,
                                            tint = if (session.isPaused) LimeDeepInk else PureWhite,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (session.isPaused) "Resume" else "Pause",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (session.isPaused) LimeDeepInk else PureWhite
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { if (!isControlsLocked) onStop() },
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.Transparent,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.horizontalGradient(listOf(LimeBright, LimeAccent)))
                                        .testTag("stop_gps_button")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stop,
                                            contentDescription = "Stop & Save",
                                            tint = LimeDeepInk,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Stop",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = LimeDeepInk
                                        )
                                    }
                                }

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
                                        .size(48.dp)
                                        .background(if (isControlsLocked) walkPalette.goldSoft else walkPalette.emeraldSoft, CircleShape)
                                ) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "Lock controls",
                                        tint = if (walkPalette.isDark) LimeAccent else ForestGreenDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = walkPalette.cardBorder)

                        // Pace (min/km) 7:30 + Smooth Green Line Graph
                        PaceSparklineSection(
                            speedKmHr = session.speedKmHr
                        )
                    }
                }

                // Live Steps Counter + Calories Card (below main tracker sheet)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "TRACKER STEPS",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = walkPalette.inkSecondary
                            )
                            Text(
                                text = NumberFormat.getIntegerInstance(Locale("en", "IN")).format(session.stepsCount),
                                style = MaterialTheme.typography.headlineLarge,
                                color = walkPalette.inkPrimary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("tracker_steps_counter")
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CALORIES BURNED",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = walkPalette.inkSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = SurakshaOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${session.caloriesKcal} Kcal",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = walkPalette.inkPrimary
                                )
                            }
                        }
                    }
                }

                if (session.isTracking) {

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
                                SafetyLocationHelper.launchDirectWhatsApp(
                                    context = context,
                                    message = shareText,
                                    phoneNumber = primaryContactPhone,
                                    chooserTitle = "Share Live Walking Track"
                                )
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
                            Text("Share Live Walking Track on WhatsApp", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                Text("+Track Route Point (GPS Test)", style = MaterialTheme.typography.labelLarge, color = SurakshaGreenDark)
                            }
                        }

                        OutlinedButton(
                            onClick = { showMusicDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_music_player_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, SurakshaOrange)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isMusicPlaying) "♫ Playing: $currentSongTitle" else "♫ Walk Music & Workout Player", style = MaterialTheme.typography.labelLarge, color = SurakshaOrange, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                // Google Places API + Google Routes API Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Route, contentDescription = null, tint = RefBlue)
                                Column {
                                    Text(
                                        text = "Google Places & Route Planner",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = RefBlueDark
                                    )
                                    Text(
                                        text = if (GooglePlacesAndRoutesService.isGoogleMapsKeyConfigured()) {
                                            "Google Places & Routes API Active ✓"
                                        } else {
                                            "Places Search & Walk Route Ready (OSM/OSRM + Google Key)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                            }

                            if (activeComputedRoute != null || discoveredPlaces.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        activeComputedRoute = null
                                        selectedDestinationPlace = null
                                        discoveredPlaces = emptyList()
                                        placesSourceLabel = null
                                        selectedPlaceCategory = null
                                    }
                                ) {
                                    Text("Clear", color = SurakshaOrange)
                                }
                            }
                        }

                        // Travel Mode Toggle: Walk Route vs Drive Route
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RouteTravelMode.entries.forEach { mode ->
                                val isSelected = selectedTravelMode == mode
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedTravelMode = mode
                                        val dest = selectedDestinationPlace
                                        if (dest != null) {
                                            isRouteLoading = true
                                            scope.launch {
                                                activeComputedRoute = GooglePlacesAndRoutesService.computeRoute(
                                                    originLat = currentCoords.first,
                                                    originLng = currentCoords.second,
                                                    destLat = dest.latitude,
                                                    destLng = dest.longitude,
                                                    destinationName = dest.name,
                                                    travelMode = mode
                                                )
                                                isRouteLoading = false
                                            }
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (mode == RouteTravelMode.WALK) Icons.AutoMirrored.Rounded.DirectionsWalk else Icons.Rounded.DirectionsCar,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(mode.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RefBlue,
                                        selectedLabelColor = PureWhite,
                                        selectedLeadingIconColor = PureWhite
                                    )
                                )
                            }
                        }

                        // Search Bar for Google Places API
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = placeSearchQuery,
                                onValueChange = { placeSearchQuery = it },
                                placeholder = { Text("Search park, temple, hospital...") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("google_places_search_input"),
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        if (placeSearchQuery.isNotBlank()) {
                                            selectedPlaceCategory = null
                                            isPlacesLoading = true
                                            scope.launch {
                                                val res = GooglePlacesAndRoutesService.searchPlaces(
                                                    query = placeSearchQuery,
                                                    nearLat = currentCoords.first,
                                                    nearLng = currentCoords.second
                                                )
                                                discoveredPlaces = res.places
                                                placesSourceLabel = res.sourceLabel
                                                isPlacesLoading = false
                                            }
                                        }
                                    }
                                ),
                                trailingIcon = {
                                    if (placeSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { placeSearchQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                        }
                                    }
                                }
                            )

                            Button(
                                onClick = {
                                    if (placeSearchQuery.isNotBlank()) {
                                        selectedPlaceCategory = null
                                        isPlacesLoading = true
                                        scope.launch {
                                            val res = GooglePlacesAndRoutesService.searchPlaces(
                                                query = placeSearchQuery,
                                                nearLat = currentCoords.first,
                                                nearLng = currentCoords.second
                                            )
                                            discoveredPlaces = res.places
                                            placesSourceLabel = res.sourceLabel
                                            isPlacesLoading = false
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RefBlue, contentColor = PureWhite),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("google_places_search_button")
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search places")
                            }
                        }

                        // Quick Nearby Places Category Chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PlaceQuickCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedPlaceCategory == cat,
                                    onClick = {
                                        selectedPlaceCategory = cat
                                        isPlacesLoading = true
                                        scope.launch {
                                            val res = GooglePlacesAndRoutesService.searchNearbyPlaces(
                                                category = cat,
                                                lat = currentCoords.first,
                                                lng = currentCoords.second
                                            )
                                            discoveredPlaces = res.places
                                            placesSourceLabel = res.sourceLabel
                                            isPlacesLoading = false
                                        }
                                    },
                                    label = { Text(cat.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SurakshaGreen,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }

                        if (isPlacesLoading || isRouteLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = RefBlue)
                                Text(
                                    text = if (isRouteLoading) "Calculating route..." else "Searching nearby places...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RefBlueDark
                                )
                            }
                        }

                        // Active Route Summary Banner
                        val route = activeComputedRoute
                        if (route != null) {
                            Surface(
                                color = RefBlueSoft,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, RefBlueBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Route to ${route.destinationName}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = RefBlueDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        val km = route.distanceMeters / 1000f
                                        val mins = (route.durationSeconds / 60).coerceAtLeast(1)
                                        Text(
                                            text = String.format(Locale.US, "%.2f km • %d min", km, mins),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = SurakshaGreenDark
                                        )
                                    }
                                    Text(
                                        text = route.sourceLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                    route.steps.take(3).forEachIndexed { idx, step ->
                                        Text(
                                            text = "${idx + 1}. ${step.instruction} (${step.distanceMeters}m)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkPrimary
                                        )
                                    }
                                    selectedDestinationPlace?.let { dest ->
                                        OutlinedButton(
                                            onClick = {
                                                SafetyLocationHelper.openGoogleMaps(
                                                    context = context,
                                                    latitude = dest.latitude,
                                                    longitude = dest.longitude,
                                                    label = dest.name
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth().height(42.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, RefBlue)
                                        ) {
                                            Icon(Icons.Rounded.Directions, contentDescription = null, tint = RefBlue, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Open Turn-by-Turn in Google Maps", color = RefBlueDark, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }

                        // Discovered Places List
                        placesSourceLabel?.let { src ->
                            Text(
                                text = "$src • ${discoveredPlaces.size} places found",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }

                        discoveredPlaces.take(5).forEach { place ->
                            val isSelectedDest = selectedDestinationPlace?.id == place.id
                            Surface(
                                color = if (isSelectedDest) SurakshaGreenSoft else SurfaceMuted,
                                shape = RoundedCornerShape(14.dp),
                                border = if (isSelectedDest) BorderStroke(1.dp, SurakshaGreen) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = if (isSelectedDest) SurakshaGreenDark else RefBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = place.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = place.address,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val distText = if (place.distanceMeters >= 1000) {
                                                String.format(Locale.US, "%.1f km", place.distanceMeters / 1000f)
                                            } else {
                                                "${place.distanceMeters} m"
                                            }
                                            Text(
                                                text = "${place.categoryLabel} • $distText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SurakshaGreenDark
                                            )
                                            place.rating?.let { r ->
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(12.dp))
                                                    Text(String.format(Locale.US, "%.1f", r), style = MaterialTheme.typography.labelSmall, color = SurakshaOrange)
                                                }
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            selectedDestinationPlace = place
                                            isRouteLoading = true
                                            scope.launch {
                                                activeComputedRoute = GooglePlacesAndRoutesService.computeRoute(
                                                    originLat = currentCoords.first,
                                                    originLng = currentCoords.second,
                                                    destLat = place.latitude,
                                                    destLng = place.longitude,
                                                    destinationName = place.name,
                                                    travelMode = selectedTravelMode
                                                )
                                                isRouteLoading = false
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = RefBlue, contentColor = PureWhite),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Route", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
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
                            colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                            border = BorderStroke(1.dp, walkPalette.cardBorder),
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

                                LeafletOsmMapView(
                                    centerLat = summary.routePoints.lastOrNull()?.latitude ?: SafetyLocationHelper.KOTHAGUDEM_LAT,
                                    centerLng = summary.routePoints.lastOrNull()?.longitude ?: SafetyLocationHelper.KOTHAGUDEM_LNG,
                                    defaultZoom = SafetyLocationHelper.KOTHAGUDEM_ZOOM,
                                    routePoints = summary.routePoints,
                                    isTracking = false,
                                    isPaused = false,
                                    isSatellite = isSatelliteMode,
                                    hasLocationPermission = hasLocationPermission,
                                    enableWatchPosition = false,
                                    showRecenterButton = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )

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
                                            SafetyLocationHelper.launchDirectWhatsApp(
                                                context = context,
                                                message = shareMessage,
                                                phoneNumber = primaryContactPhone,
                                                chooserTitle = "Share on WhatsApp"
                                            )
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

                // Music Player Dialog
                if (showMusicDialog) {
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { showMusicDialog = false },
                        icon = { Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(32.dp)) },
                        title = { Text("Walk & Workout Music Player", style = MaterialTheme.typography.titleLarge) },
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(bilingualText("Walk చేస్తున్నప్పుడు మీ favorite పాటలు ఎంజాయ్ చేయండి!"), style = MaterialTheme.typography.bodyMedium)
                                
                                Button(
                                    onClick = {
                                        val query = if (currentSongTitle.isNotEmpty()) currentSongTitle else "Walking Workout Telugu"
                                        val spotifyIntent = context.packageManager.getLaunchIntentForPackage("com.spotify.music")
                                            ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/search/" + Uri.encode(query)))
                                        try {
                                            context.startActivity(spotifyIntent)
                                        } catch (e: Exception) {
                                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/search/" + Uri.encode(query)))
                                            context.startActivity(webIntent)
                                        }
                                        Toast.makeText(context, "Connecting to Spotify...", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Connect to Spotify", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                val playlist = listOf(
                                    "Telugu Workout Energy Beats",
                                    "Morning Walk Flute & Nature",
                                    "Power Running Motivation Mix",
                                    "Calm Evening Walk Melodies"
                                )
                                playlist.forEach { song ->
                                    Surface(
                                        onClick = {
                                            currentSongTitle = song
                                            isMusicPlaying = true
                                            Toast.makeText(context, "Playing: $song", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (currentSongTitle == song && isMusicPlaying) SurakshaOrangeSoft else SurfaceMuted,
                                        border = if (currentSongTitle == song && isMusicPlaying) BorderStroke(1.dp, SurakshaOrange) else null,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (currentSongTitle == song && isMusicPlaying) Icons.Rounded.PlayArrow else Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = if (currentSongTitle == song && isMusicPlaying) SurakshaOrange else InkSecondary
                                            )
                                            Text(
                                                text = song,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (currentSongTitle == song && isMusicPlaying) FontWeight.Bold else FontWeight.Normal),
                                                color = InkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    isMusicPlaying = !isMusicPlaying
                                    Toast.makeText(context, if (isMusicPlaying) "Music Playing" else "Music Paused", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange)
                            ) {
                                Text(if (isMusicPlaying) "Pause Music" else "Play Music")
                            }
                        },
                        dismissButton = {
                            androidx.compose.material3.TextButton(onClick = { showMusicDialog = false }) {
                                Text("Close")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaceSparklineSection(
    speedKmHr: Float
) {
    val walkPalette = WalkTheme.colors
    val paceLabel = remember(speedKmHr) {
        if (speedKmHr > 0.5f) {
            val totalMins = 60f / speedKmHr
            val m = totalMins.toInt().coerceIn(2, 20)
            val s = ((totalMins - m) * 60f).toInt().coerceIn(0, 59)
            String.format(Locale.US, "%d:%02d", m, s)
        } else {
            "7:30"
        }
    }
    val points = remember(speedKmHr) {
        val boost = (speedKmHr / 6f).coerceIn(0.65f, 1.25f)
        listOf(
            0.42f,
            0.54f,
            0.46f,
            (0.68f * boost).coerceAtMost(0.92f),
            0.60f,
            (0.84f * boost).coerceAtMost(0.95f),
            0.66f,
            0.72f,
            0.62f
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pace (min/km)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = walkPalette.inkPrimary
            )
            Text(
                text = paceLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = walkPalette.inkPrimary
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
        ) {
            val w = size.width
            val h = size.height
            val pad = 8.dp.toPx()
            val usableW = (w - pad * 2f).coerceAtLeast(1f)
            val usableH = (h - pad * 2f).coerceAtLeast(1f)
            val stepX = usableW / (points.size - 1).coerceAtLeast(1)

            // Subtle horizontal guide lines
            for (i in 1..2) {
                val y = pad + (usableH * i / 3f)
                drawLine(
                    color = walkPalette.cardBorder.copy(alpha = 0.65f),
                    start = Offset(pad, y),
                    end = Offset(w - pad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, v ->
                Offset(
                    x = pad + idx * stepX,
                    y = pad + (1f - v.coerceIn(0.1f, 0.95f)) * usableH
                )
            }

            val linePath = Path().apply {
                coords.forEachIndexed { idx, pt ->
                    if (idx == 0) {
                        moveTo(pt.x, pt.y)
                    } else {
                        val prev = coords[idx - 1]
                        val ctrlX = (prev.x + pt.x) / 2f
                        cubicTo(ctrlX, prev.y, ctrlX, pt.y, pt.x, pt.y)
                    }
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(LimeBright.copy(alpha = 0.30f), Color.Transparent)
                )
            )

            drawPath(
                path = linePath,
                color = EmeraldProgress,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            coords.forEach { pt ->
                drawCircle(color = PureWhite, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = EmeraldProgress, radius = 2.8.dp.toPx(), center = pt)
            }
        }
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
    val walkPalette = WalkTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = walkPalette.cardMuted,
        border = BorderStroke(1.dp, walkPalette.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = walkPalette.inkPrimary,
                maxLines = 1,
                softWrap = false
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = walkPalette.inkSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

private fun formatMinutesSeconds(totalSec: Int): String {
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun formatHoursMinutesSeconds(totalSec: Int): String {
    val safeSec = totalSec.coerceAtLeast(0)
    val hrs = safeSec / 3600
    val mins = (safeSec % 3600) / 60
    val secs = safeSec % 60
    return String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
}
