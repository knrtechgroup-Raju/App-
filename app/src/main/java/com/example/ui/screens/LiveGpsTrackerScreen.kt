package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppDestination
import com.example.data.GpsWalkMode
import com.example.data.LiveGpsSessionState
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LiveGpsTrackerScreen(
    session: LiveGpsSessionState,
    strings: LocalizedStrings,
    primaryContactPhone: String? = null,
    statusBannerMessage: String? = null,
    dailyStepsTotal: Int = 0,
    totalRewardBadges: Int = 12,
    onWebViewLocationUpdate: (Double, Double, Float) -> Unit = { _, _, _ -> },
    onSelectMode: (GpsWalkMode) -> Unit = {},
    onResetRoute: () -> Unit = {},
    onStartWalk: () -> Unit,
    onStartRun: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSimulateStep: () -> Unit,
    onStop: () -> Unit,
    onShareSummarySocial: () -> Unit,
    onDismissSummary: () -> Unit,
    onDismissBanner: () -> Unit = {},
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAlertsDialog by remember { mutableStateOf(false) }
    var showShareConsentDialog by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(SafetyLocationHelper.hasLocationPermission(context))
    }
    var liveLatLng by remember {
        mutableStateOf(SafetyLocationHelper.resolveCurrentCoordinates(context))
    }
    var compassDegrees by remember { mutableFloatStateOf(0f) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission =
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                SafetyLocationHelper.hasLocationPermission(context)
    }

    fun requestPermissionsNow() {
        val perms = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    @SuppressLint("MissingPermission")
    LaunchedEffect(hasLocationPermission) {
        if (!hasLocationPermission) {
            requestPermissionsNow()
        } else {
            val client = LocationServices.getFusedLocationProviderClient(context)
            runCatching {
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            liveLatLng = loc.latitude to loc.longitude
                            if (SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                                SafetyLocationHelper.updateFreshCoordinates(loc.latitude, loc.longitude)
                            }
                        }
                    }
            }
        }
    }

    // Real GPS listener synced at 2-second cadence while active
    @SuppressLint("MissingPermission")
    DisposableEffect(hasLocationPermission, session.isTracking) {
        if (!hasLocationPermission) return@DisposableEffect onDispose {}
        val client = LocationServices.getFusedLocationProviderClient(context)
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1500L)
            .build()
        val cb = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val best = result.locations.minByOrNull { it.accuracy }
                if (best != null) {
                    liveLatLng = best.latitude to best.longitude
                    if (SafetyLocationHelper.isValidIndianCoordinate(best.latitude, best.longitude)) {
                        SafetyLocationHelper.updateFreshCoordinates(best.latitude, best.longitude)
                    }
                    if (session.isTracking) {
                        onWebViewLocationUpdate(best.latitude, best.longitude, best.accuracy)
                    }
                }
            }
        }
        runCatching { client.requestLocationUpdates(req, cb, Looper.getMainLooper()) }
        onDispose { runCatching { client.removeLocationUpdates(cb) } }
    }

    // Real Compass Azimuth via Rotation Vector (fallback silent if absent)
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensorManager == null || rotationSensor == null) {
            return@DisposableEffect onDispose {}
        }
        val listener = object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                compassDegrees = ((deg + 360f) % 360f)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            runCatching { sensorManager.unregisterListener(listener) }
        }
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    // Calculate live coins earned proportional to distance/steps (matches +12 default nicely)
    val liveCoinsEarned = remember(session.completedKm, session.routeReachedFinish) {
        if (session.routeReachedFinish) {
            120
        } else {
            (session.completedKm * 10f).roundToInt().coerceAtLeast(if (session.completedKm > 0f) 1 else 0)
        }
    }

    val mapsLink = remember(liveLatLng) {
        SafetyLocationHelper.buildGoogleMapsLocationLink(liveLatLng.first, liveLatLng.second)
    }

    fun shareLocationToFamilyWithConsent() {
        val msg = String.format(
            Locale.US,
            "WalkSuraksha Live Safety Location\nMode: %s • Distance: %.2f km\nLive Map: %s",
            session.mode.label,
            session.completedKm,
            mapsLink
        )
        runCatching {
            if (!primaryContactPhone.isNullOrBlank()) {
                val smsUri = Uri.parse("smsto:${primaryContactPhone.trim()}")
                val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                    putExtra("sms_body", msg)
                }
                context.startActivity(smsIntent)
            } else {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, msg)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Live Location to Family"))
            }
        }
        scope.launch {
            snackbarHostState.showSnackbar("Live location link ready to share with consent")
        }
    }

    fun shareOnWhatsApp() {
        val msg = String.format(
            Locale.US,
            "WalkSuraksha Live %s Location 🚶\nSteps: %,d | Distance: %.2f km | Time: %02d:%02d\nTrack me live: %s",
            session.mode.label,
            if (session.stepsCount > 0) session.stepsCount else dailyStepsTotal,
            session.completedKm,
            session.elapsedSeconds / 60,
            session.elapsedSeconds % 60,
            mapsLink
        )
        runCatching {
            val encoded = URLEncoder.encode(msg, "UTF-8")
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded"))
            context.startActivity(waIntent)
        }.onFailure {
            runCatching {
                val fallback = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, msg)
                }
                context.startActivity(Intent.createChooser(fallback, "Share Location via WhatsApp"))
            }
        }
    }

    fun shareWalkProgress() {
        val shareBody = String.format(
            Locale.US,
            "WalkSuraksha %s Complete!\nCompleted: %.2f / %.2f km\nSteps: %,d | Calories: %d kcal\nEarned +%d Coins! %s",
            session.mode.label,
            session.completedKm,
            session.targetDistanceKm,
            session.stepsCount,
            session.caloriesKcal,
            session.summary?.earnedCoins ?: liveCoinsEarned,
            mapsLink
        )
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareBody)
            }
            context.startActivity(Intent.createChooser(intent, "Share Walk Summary"))
        }
        onShareSummarySocial()
    }

    // Exact Deep Teal Background #062E2B to #0B4F4A
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WalkDeepTealTop, Color(0xFF083E3A), WalkDeepTealBottom)
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                WalkScreenBottomNavBar(
                    rewardBadgeCount = totalRewardBadges,
                    onNavigate = onNavigate
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WalkStaggerFadeUp(delayMillis = 0) {
                        WalkScreenV2TopHeader(
                            isTracking = session.isTracking,
                            isPaused = session.isPaused,
                            onBellClick = { showAlertsDialog = true },
                            onProfileClick = { onNavigate(AppDestination.Account) }
                        )
                    }

                    WalkStaggerFadeUp(delayMillis = 70) {
                        WalkLiveGpsMapCard(
                            session = session,
                            hasLocationPermission = hasLocationPermission,
                            liveLatLng = liveLatLng,
                            compassDegrees = compassDegrees,
                            onRequestPermission = { requestPermissionsNow() },
                            onRecenterNotice = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }

                    WalkStaggerFadeUp(delayMillis = 140) {
                        WalkStatsFourCardsRow(
                            session = session,
                            dailyStepsTotal = dailyStepsTotal
                        )
                    }

                    WalkStaggerFadeUp(delayMillis = 200) {
                        WalkRunV2ToggleBar(
                            selectedMode = session.mode,
                            onSelectMode = { mode ->
                                onSelectMode(mode)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (mode == GpsWalkMode.RUN) {
                                            "Run mode active — calories recalculated"
                                        } else {
                                            "Walk mode active — calories recalculated"
                                        }
                                    )
                                }
                            }
                        )
                    }

                    WalkStaggerFadeUp(delayMillis = 250) {
                        WalkPrimaryControlsRow(
                            isTracking = session.isTracking,
                            isPaused = session.isPaused,
                            onStartOrPause = {
                                when {
                                    !session.isTracking -> {
                                        if (session.mode == GpsWalkMode.RUN) onStartRun() else onStartWalk()
                                    }
                                    session.isPaused -> onResume()
                                    else -> onPause()
                                }
                            },
                            onStop = {
                                if (session.isTracking || session.completedKm > 0f) {
                                    onStop()
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Tap Start first to begin GPS walk tracking")
                                    }
                                }
                            }
                        )
                    }

                    WalkStaggerFadeUp(delayMillis = 300) {
                        WalkCoinsEarnedGoldBanner(
                            earnedCoins = liveCoinsEarned,
                            onViewRewards = { onNavigate(AppDestination.Reward) }
                        )
                    }

                    WalkStaggerFadeUp(delayMillis = 350) {
                        WalkSafetyUtilityButtonsRow(
                            onSafetyClick = { onNavigate(AppDestination.EmergencyContacts) },
                            onShareLocationClick = { showShareConsentDialog = true },
                            onWhatsAppClick = { shareOnWhatsApp() }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    // Consent Dialog for Sharing Live Location to Family
    if (showShareConsentDialog) {
        ShareLocationConsentDialog(
            liveCoordsText = String.format(
                Locale.US,
                "GPS: %.5f, %.5f • %s",
                liveLatLng.first,
                liveLatLng.second,
                mapsLink
            ),
            onDismiss = { showShareConsentDialog = false },
            onConfirmShare = {
                showShareConsentDialog = false
                shareLocationToFamilyWithConsent()
            }
        )
    }

    // Alerts Dialog from Bell Icon
    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            containerColor = Color(0xFF0A3D38),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = Color(0xFF7CE8A0)
                )
            },
            title = {
                Text("Live GPS Alerts లైవ్ అలర్ట్స్", fontWeight = FontWeight.Bold, color = PureWhite)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• GPS Accuracy: ±${session.accuracyMeters} m • Compass: ${compassDegrees.roundToInt()}°",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "• Completed: %.2f km • Remaining: %.2f km",
                            session.completedKm,
                            session.remainingKm
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCDE5DF)
                    )
                    Text(
                        text = "• యాప్ బ్యాక్‌గ్రౌండ్‌లో ఉన్నా నోటిఫికేషన్ ద్వారా ట్రాకింగ్ కొనసాగుతుంది.",
                        fontFamily = NotoSansTeluguFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9EEAB8)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAlertsDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WalkMintLimeEnd,
                        contentColor = WalkMintDarkInk
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Walk Summary Dialog saved to Firestore walk_history + users coins
    val activeSummary = session.summary
    if (activeSummary != null) {
        WalkCompletedSummaryDialog(
            summary = activeSummary,
            routeReachedFinish = session.routeReachedFinish,
            elapsedSeconds = session.elapsedSeconds,
            onShare = { shareWalkProgress() },
            onDismiss = onDismissSummary
        )
    }
}
