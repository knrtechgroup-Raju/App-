package com.example.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.GpsPoint
import com.example.data.LiveGpsSessionState
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import java.util.Locale

private val MapBlueDot = Color(0xFF0288D1)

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
    var isSatelliteMode by remember { mutableStateOf(true) } // Default to Satellite Mode active
    var isControlsLocked by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(strings.gpsTrackerTitle, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text("Live Satellite & Standard Map", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.9f))
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = PureWhite)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurakshaGreen)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                // Main Satellite Map WebView Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B132B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Interactive Satellite & Standard Map WebView
                        SatelliteMapWebView(
                            isSatellite = isSatelliteMode,
                            points = session.routePoints,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("satellite_map_webview")
                        )

                        // Top Overlay: GPS Status Badge & Satellite Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(50),
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isSatelliteMode) Color(0xFFFF5722) else SurakshaGreen)
                                    ) { }
                                    Text(
                                        text = if (isSatelliteMode) "🛰️ SATELLITE VIEW" else "🗺️ STANDARD MAP",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SurakshaGreenDark
                                    )
                                }
                            }

                            // Satellite Toggle Button
                            Button(
                                onClick = { isSatelliteMode = !isSatelliteMode },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSatelliteMode) SurakshaOrange else PureWhite,
                                    contentColor = if (isSatelliteMode) PureWhite else SurakshaGreenDark
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isSatelliteMode) "Satellite ON" else "Standard Map",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Bottom Overlay inside map: Distance Counter & Progress bar
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(PureWhite.copy(alpha = 0.95f))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.2f", session.distanceKm),
                                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Km",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            val progressFraction = (session.distanceKm / 5.0f).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = SurakshaOrange,
                                trackColor = SurakshaOrange.copy(alpha = 0.2f),
                            )
                        }
                    }
                }

                // Three Metrics Tile Row (Time, Pace, Kcal)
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
                        value = String.format(Locale.US, "%.1f", session.speedKmHr.coerceAtLeast(4.0f)),
                        label = "Min/Km",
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

                // Interactive Controls Row (Settings, Pause/Resume, Lock)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Settings Button
                        IconButton(
                            onClick = { android.widget.Toast.makeText(context, "Satellite GPS • High Accuracy Mode Active", android.widget.Toast.LENGTH_SHORT).show() },
                            modifier = Modifier
                                .size(50.dp)
                                .background(SurakshaGreenSoft, CircleShape)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = SurakshaGreenDark)
                        }

                        // Main Pause / Resume / Start Button
                        if (!session.isTracking) {
                            Button(
                                onClick = onStartWalk,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .padding(horizontal = 12.dp)
                                    .testTag("start_gps_walk_button"),
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Live Walk", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        } else {
                            Button(
                                onClick = { if (session.isPaused) onResume() else onPause() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .padding(horizontal = 12.dp)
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
                        }

                        // Lock / Stop Button
                        IconButton(
                            onClick = {
                                if (session.isTracking) {
                                    onStop()
                                } else {
                                    isControlsLocked = !isControlsLocked
                                    android.widget.Toast.makeText(context, if (isControlsLocked) "Screen Locked 🔒" else "Screen Unlocked 🔓", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .background(if (isControlsLocked) SurakshaOrange.copy(alpha = 0.2f) else SurakshaGreenSoft, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (session.isTracking) Icons.Rounded.Stop else Icons.Rounded.Lock,
                                contentDescription = "Lock",
                                tint = if (session.isTracking) Color(0xFFD32F2F) else SurakshaGreenDark
                            )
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
                                val lastPt = session.routePoints.lastOrNull()
                                val mapLink = if (lastPt != null) "https://maps.google.com/?q=${lastPt.latitude},${lastPt.longitude}" else ""
                                val shareText = String.format(
                                    Locale.US,
                                    "🚶 Walk & Suraksha Live Track!\nDistance: %.2f KM\nTime: %d mins\nCalories: %d Kcal\n📍 Live GPS Location: %s",
                                    session.distanceKm,
                                    session.elapsedSeconds / 60,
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
                            Text("Share Live Walking Track on WhatsApp 📍", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedButton(
                            onClick = onSimulateStep,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SurakshaGreen)
                        ) {
                            Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, tint = SurakshaGreenDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simulate GPS Step", color = SurakshaGreenDark)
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
                        val shareMessage = "🚶 $summaryLine — Walk & Suraksha lo mee health & family safety track cheyandi!"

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
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SurakshaGreen)
                                        Text(
                                            text = "Walk Completed Successfully! 🎉",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = SurakshaGreenDark
                                        )
                                    }
                                }

                                SatelliteMapWebView(
                                    isSatellite = isSatelliteMode,
                                    points = summary.routePoints,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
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
                                        modifier = Modifier.padding(14.dp)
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
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                                    ) {
                                        Text("WhatsApp (+5)", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Button(
                                        onClick = {
                                            SafetyLocationHelper.launchSocialShare(context, shareMessage, "com.facebook.katana", "Share on Facebook")
                                            onShareSummarySocial()
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = MapBlueDot, contentColor = PureWhite)
                                    ) {
                                        Text("Facebook", style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                OutlinedButton(
                                    onClick = onDismissSummary,
                                    modifier = Modifier.fillMaxWidth(),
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
private fun SatelliteMapWebView(
    isSatellite: Boolean,
    points: List<GpsPoint>,
    modifier: Modifier = Modifier
) {
    val lastPoint = points.lastOrNull() ?: GpsPoint(17.3850, 78.4867, 0L)
    val lat = lastPoint.latitude
    val lng = lastPoint.longitude

    val tileUrl = if (isSatellite) {
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
    } else {
        "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
    }

    val latLngsJson = points.joinToString(prefix = "[", postfix = "]") { "[${it.latitude}, ${it.longitude}]" }

    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
                body, html { margin: 0; padding: 0; height: 100%; width: 100%; background: #0B132B; }
                #map { height: 100%; width: 100%; }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map = L.map('map', {zoomControl: false}).setView([$lat, $lng], 16);
                L.tileLayer('$tileUrl', {
                    maxZoom: 19,
                    attribution: 'Satellite Map'
                }).addTo(map);

                var pts = $latLngsJson;
                if (pts.length > 0) {
                    var polyline = L.polyline(pts, {color: '#FF5722', weight: 6, opacity: 0.95}).addTo(map);
                    map.setView(pts[pts.length - 1], 16);
                    L.circleMarker(pts[pts.length - 1], {
                        radius: 9,
                        color: '#FFFFFF',
                        fillColor: '#FF5722',
                        fillOpacity: 1.0
                    }).addTo(map).bindPopup("Mee Live Location").openPopup();
                } else {
                    L.marker([$lat, $lng]).addTo(map).bindPopup("Mee Live Location").openPopup();
                }
            </script>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                loadDataWithBaseURL("https://unpkg.com", htmlContent, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://unpkg.com", htmlContent, "text/html", "UTF-8", null)
        },
        modifier = modifier
    )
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
