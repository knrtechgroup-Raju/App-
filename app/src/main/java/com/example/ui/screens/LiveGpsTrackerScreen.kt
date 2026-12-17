package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Looper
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppDestination
import com.example.data.GpsWalkMode
import com.example.data.LiveGpsSessionState
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefCanvasBg
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LiveGpsTrackerScreen(
    session: LiveGpsSessionState,
    strings: LocalizedStrings,
    primaryContactPhone: String? = null,
    statusBannerMessage: String? = null,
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

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(SafetyLocationHelper.hasLocationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission =
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                SafetyLocationHelper.hasLocationPermission(context)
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
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { loc ->
                        if (loc != null && SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                            SafetyLocationHelper.updateFreshCoordinates(loc.latitude, loc.longitude)
                        }
                    }
            }
        }
    }

    // Real GPS listener synced at 2-second cadence while screen is active
    @SuppressLint("MissingPermission")
    DisposableEffect(hasLocationPermission, session.isTracking) {
        if (!hasLocationPermission) return@DisposableEffect onDispose {}
        val client = LocationServices.getFusedLocationProviderClient(context)
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1500L)
            .build()
        val cb = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val best = result.locations
                    .filter { SafetyLocationHelper.isValidIndianCoordinate(it.latitude, it.longitude) }
                    .minByOrNull { it.accuracy }
                if (best != null) {
                    SafetyLocationHelper.updateFreshCoordinates(best.latitude, best.longitude)
                    if (session.isTracking) {
                        onWebViewLocationUpdate(best.latitude, best.longitude, best.accuracy)
                    }
                }
            }
        }
        runCatching { client.requestLocationUpdates(req, cb, Looper.getMainLooper()) }
        onDispose { runCatching { client.removeLocationUpdates(cb) } }
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    fun shareWalkProgress() {
        val shareBody = String.format(
            Locale.US,
            "WalkSuraksha Live Walking Track (Hyderabad)\nCompleted: %.2f / %.2f km\nSteps: %,d | Calories: %d kcal\nEarned +120 Coins!",
            session.completedKm,
            session.targetDistanceKm,
            session.stepsCount,
            session.caloriesKcal
        )
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareBody)
            }
            context.startActivity(Intent.createChooser(intent, "Share Walking Track"))
        }
        onShareSummarySocial()
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            WalkingTrackBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = {},
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ForestGreenDeep, ForestGreenMid, ForestGreenPrimary, ForestGreenDeep)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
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
                    WalkingTrackTopBar(
                        accuracyMeters = session.accuracyMeters,
                        isTracking = session.isTracking,
                        isPaused = session.isPaused,
                        routeReachedFinish = session.routeReachedFinish,
                        onBack = onBack,
                        onOpenSettings = { showSettingsDialog = true },
                        onOpenNotifications = { showAlertsDialog = true }
                    )

                    HyderabadTwoColorRouteMapCard(
                        session = session,
                        onMapZoomNotice = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )

                    AnimatedVisibility(visible = session.routeReachedFinish) {
                        WalkCompletedRewardBanner(
                            savedToFirebase = session.isCompletionRewardSaved || session.summary?.savedToFirebase == true,
                            onStartFreshWalk = {
                                onResetRoute()
                                onStartWalk()
                            },
                            onShareReward = { shareWalkProgress() }
                        )
                    }

                    // Clean rounded off-white container matching reference layout
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = RefCanvasBg,
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.7f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            // Subtle drag handle accent like reference
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFD5DFD9))
                                    .align(Alignment.CenterHorizontally)
                            )

                            WalkRunModeSelectorRow(
                                selectedMode = session.mode,
                                onSelectMode = { mode ->
                                    onSelectMode(mode)
                                    if (session.isTracking) {
                                        if (mode == GpsWalkMode.RUN) onStartRun() else onStartWalk()
                                    }
                                }
                            )

                            WalkingTrackStatsGrid(session = session)

                            WalkingTrackPaceGraphCard(
                                paceLabel = session.paceLabel,
                                paceSamples = session.paceSamples,
                                elapsedSeconds = session.elapsedSeconds
                            )

                            WalkingTogetherPartnerCard(
                                routeReachedFinish = session.routeReachedFinish
                            )
                        }
                    }

                    WalkingTrackActionButtons(
                        isTracking = session.isTracking,
                        isPaused = session.isPaused,
                        onPauseOrResume = {
                            when {
                                !session.isTracking -> {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Tap Start Walk or Start Run to begin live GPS tracking")
                                    }
                                }
                                session.isPaused -> onResume()
                                else -> onPause()
                            }
                        },
                        onStop = {
                            onStop()
                        },
                        onStartWalk = {
                            onSelectMode(GpsWalkMode.WALK)
                            onStartWalk()
                        },
                        onStartRun = {
                            onSelectMode(GpsWalkMode.RUN)
                            onStartRun()
                        }
                    )

                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }

    // Settings Dialog (GPS interval / Reset route / Permission)
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.GpsFixed,
                    contentDescription = null,
                    tint = ForestGreenPrimary
                )
            },
            title = {
                Text("Walking Track GPS Settings", fontWeight = FontWeight.ExtraBold, color = InkPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Live GPS updates every 2 seconds along MG Road \u2192 KBR Park \u2192 Necklace Sagar Lake (2.10 km).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Text(
                        text = "Current accuracy: \u00B1${session.accuracyMeters} m \u2022 Partner sync: Priya (${session.priyaAheadMeters} m ahead)",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreenPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetRoute()
                        showSettingsDialog = false
                        scope.launch { snackbarHostState.showSnackbar("Route reset to Start • 0.0 km") }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreenPrimary,
                        contentColor = PureWhite
                    )
                ) {
                    Text("Reset to Start")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Close", color = ForestGreenPrimary)
                }
            }
        )
    }

    // Notifications / Alerts Dialog
    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = ForestGreenPrimary
                )
            },
            title = {
                Text("Live Route Alerts", fontWeight = FontWeight.ExtraBold, color = InkPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "\u2022 GPS Signal Active: \u00B1${session.accuracyMeters} m precision at Hyderabad MG Road.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    Text(
                        text = if (session.routeReachedFinish) {
                            "\u2022 Route Complete! +120 Coins awarded for reaching Necklace Sagar Lake."
                        } else {
                            String.format(
                                Locale.US,
                                "\u2022 Remaining distance: %.2f km to Finish Flag (+120 Coins on finish).",
                                session.remainingKm
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Text(
                        text = "\u2022 Walking Partner: Priya is ${session.priyaAheadMeters} m ahead along the route.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAlertsDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    )
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Session Summary Dialog when stopped manually or finished
    val activeSummary = session.summary
    if (activeSummary != null) {
        AlertDialog(
            onDismissRequest = onDismissSummary,
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ForestGreenPrimary,
                    modifier = Modifier.size(34.dp)
                )
            },
            title = {
                Text(
                    text = if (session.routeReachedFinish) "Walk Completed! +120 Coins" else "${activeSummary.mode.label} Summary Saved",
                    fontWeight = FontWeight.ExtraBold,
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = String.format(Locale.US, "Distance Covered: %.2f km", activeSummary.distanceKm),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "Steps: ${activeSummary.steps} \u2022 Burned: ${activeSummary.caloriesKcal} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Text(
                        text = "Reward: +${activeSummary.earnedCoins} Coins" +
                            if (activeSummary.savedToFirebase) " (Saved to Firebase)" else "",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        shareWalkProgress()
                        onDismissSummary()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    )
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share +5 Coins", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onDismissSummary,
                    border = BorderStroke(1.dp, ForestGreenPrimary)
                ) {
                    Text("Done", color = ForestGreenPrimary)
                }
            }
        )
    }
}
