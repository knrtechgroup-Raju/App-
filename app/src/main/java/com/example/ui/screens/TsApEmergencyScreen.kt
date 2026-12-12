package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EmergencyDirectoryEntry
import com.example.data.EmergencyHelplineQuickItem
import com.example.data.EmergencyServiceCategory
import com.example.data.EmergencyStateFilter
import com.example.data.LiveOsmEmergencyScanner
import com.example.data.SafetyLocationHelper
import com.example.data.TsApDistrictLocation
import com.example.data.TsApEmergencyCatalog
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentTipsTealDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueBorder
import com.example.ui.theme.RefBlueDark
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefCanvasBg
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.SurakshaOrangeDark
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TsApEmergencyScreen(
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = RefCanvasBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TS & AP Emergency",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "Hospitals • Police • Fire • ACB • Helplines",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.92f)
                        )
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = PureWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AccentSosRed)
            )
        }
    ) { innerPadding ->
        TsApEmergencyDirectoryContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@Composable
fun TsApEmergencyDirectoryContent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val initialCoords = remember { SafetyLocationHelper.resolveCurrentCoordinates(context) }
    var activeLat by remember { mutableDoubleStateOf(initialCoords.first) }
    var activeLng by remember { mutableDoubleStateOf(initialCoords.second) }
    var usingLiveGps by remember { mutableStateOf(true) }
    var hasLocationPermission by remember { mutableStateOf(SafetyLocationHelper.hasLocationPermission(context)) }
    var isDeviceGpsOn by remember { mutableStateOf(SafetyLocationHelper.isDeviceLocationEnabled(context)) }
    var hasReceivedRealGpsFix by remember { mutableStateOf(false) }

    var lastScannedLat by remember { mutableDoubleStateOf(0.0) }
    var lastScannedLng by remember { mutableDoubleStateOf(0.0) }

    val nearestDistrict = remember(activeLat, activeLng) {
        TsApEmergencyCatalog.nearestDistrict(activeLat, activeLng)
    }

    var detectedPlaceTitle by remember {
        mutableStateOf(
            if (hasLocationPermission) "Detecting live GPS location..."
            else "Allow GPS or select your area"
        )
    }
    var liveOsmEntries by remember { mutableStateOf<List<EmergencyDirectoryEntry>>(emptyList()) }
    var isScanningLive by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedStateFilter by remember { mutableStateOf(EmergencyStateFilter.ALL) }
    var selectedCategory by remember { mutableStateOf(EmergencyServiceCategory.ALL) }
    var showDistrictPicker by remember { mutableStateOf(false) }

    fun triggerNearbyScan(lat: Double, lng: Double, force: Boolean = false) {
        val movedMeters = TsApEmergencyCatalog.haversineKm(lastScannedLat, lastScannedLng, lat, lng) * 1000.0
        if (!force && lastScannedLat != 0.0 && movedMeters < 150.0) {
            return
        }
        lastScannedLat = lat
        lastScannedLng = lng
        val dist = TsApEmergencyCatalog.nearestDistrict(lat, lng)
        scope.launch {
            isScanningLive = true
            val result = LiveOsmEmergencyScanner.scanNearbyEmergencyPlaces(lat, lng, dist)
            detectedPlaceTitle = result.detectedPlaceLabel
            liveOsmEntries = result.liveEntries
            isScanningLive = false
        }
    }

    fun applyLiveGpsCoordinate(lat: Double, lng: Double) {
        if (!SafetyLocationHelper.isValidIndianCoordinate(lat, lng)) return
        SafetyLocationHelper.updateFreshCoordinates(lat, lng)
        activeLat = lat
        activeLng = lng
        hasReceivedRealGpsFix = true
        isDeviceGpsOn = true
        triggerNearbyScan(lat, lng)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            SafetyLocationHelper.hasLocationPermission(context)
        hasLocationPermission = granted
        isDeviceGpsOn = SafetyLocationHelper.isDeviceLocationEnabled(context)
        if (!granted) {
            detectedPlaceTitle = "GPS Permission Needed • Tap 59 Areas to Select"
            triggerNearbyScan(activeLat, activeLng, force = true)
        }
    }

    // Automatically request location permission when opening if not yet granted
    LaunchedEffect(Unit) {
        isDeviceGpsOn = SafetyLocationHelper.isDeviceLocationEnabled(context)
        if (!hasLocationPermission) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Continuous High-Accuracy Fused + LocationManager updates whenever usingLiveGps is active
    @SuppressLint("MissingPermission")
    DisposableEffect(usingLiveGps, hasLocationPermission) {
        if (!usingLiveGps || !hasLocationPermission) {
            return@DisposableEffect onDispose {}
        }

        isDeviceGpsOn = SafetyLocationHelper.isDeviceLocationEnabled(context)
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val sysLocationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

        // Quick immediate check for fresh cached / current fix
        runCatching {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null && SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                    applyLiveGpsCoordinate(loc.latitude, loc.longitude)
                }
            }
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null && SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                        applyLiveGpsCoordinate(loc.latitude, loc.longitude)
                    }
                }
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateIntervalMillis(1500L)
            .setMaxUpdates(20)
            .build()

        val fusedCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val best = result.locations
                    .filter { SafetyLocationHelper.isValidIndianCoordinate(it.latitude, it.longitude) }
                    .minByOrNull { it.accuracy }
                if (best != null) {
                    applyLiveGpsCoordinate(best.latitude, best.longitude)
                }
            }
        }

        runCatching {
            fusedClient.requestLocationUpdates(request, fusedCallback, Looper.getMainLooper())
        }

        val sysListener = LocationListener { loc: Location ->
            if (SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                applyLiveGpsCoordinate(loc.latitude, loc.longitude)
            }
        }
        runCatching {
            if (sysLocationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true) {
                sysLocationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2500L,
                    10f,
                    sysListener,
                    Looper.getMainLooper()
                )
            }
            if (sysLocationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true) {
                sysLocationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    2500L,
                    10f,
                    sysListener,
                    Looper.getMainLooper()
                )
            }
        }

        onDispose {
            runCatching { fusedClient.removeLocationUpdates(fusedCallback) }
            runCatching { sysLocationManager?.removeUpdates(sysListener) }
        }
    }

    // Fallback scan if GPS stays idle for 2.5 seconds without a fix (e.g., emulator without GPS signal)
    LaunchedEffect(usingLiveGps, hasLocationPermission) {
        if (usingLiveGps) {
            delay(2500L)
            if (!hasReceivedRealGpsFix && lastScannedLat == 0.0) {
                isDeviceGpsOn = SafetyLocationHelper.isDeviceLocationEnabled(context)
                triggerNearbyScan(activeLat, activeLng, force = true)
            }
        }
    }

    val rankedDirectory = remember(
        liveOsmEntries,
        activeLat,
        activeLng,
        selectedStateFilter,
        selectedCategory,
        searchQuery
    ) {
        val merged = (liveOsmEntries + TsApEmergencyCatalog.curatedEntries).map { entry ->
            entry.copy(
                distanceKm = TsApEmergencyCatalog.haversineKm(activeLat, activeLng, entry.latitude, entry.longitude)
            )
        }

        val query = searchQuery.trim().lowercase(Locale.US)
        merged.filter { item ->
            val stateMatches = when (selectedStateFilter) {
                EmergencyStateFilter.ALL -> true
                EmergencyStateFilter.TELANGANA -> item.state == EmergencyStateFilter.TELANGANA || item.state == EmergencyStateFilter.ALL
                EmergencyStateFilter.ANDHRA_PRADESH -> item.state == EmergencyStateFilter.ANDHRA_PRADESH || item.state == EmergencyStateFilter.ALL
            }
            val categoryMatches = selectedCategory == EmergencyServiceCategory.ALL || item.category == selectedCategory
            val queryMatches = query.isEmpty() ||
                item.name.lowercase(Locale.US).contains(query) ||
                item.district.lowercase(Locale.US).contains(query) ||
                item.addressOrArea.lowercase(Locale.US).contains(query) ||
                item.primaryNumber.lowercase(Locale.US).contains(query) ||
                item.category.label.lowercase(Locale.US).contains(query)
            stateMatches && categoryMatches && queryMatches
        }.sortedWith(
            compareBy<EmergencyDirectoryEntry> { !it.isLiveGpsResult }
                .thenBy { it.distanceKm }
        )
    }

    Box(
        modifier = modifier.background(RefCanvasBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Live GPS Location & District/Village Selector Card
            item {
                AccentLeftBorderCard(
                    accentColor = if (!isDeviceGpsOn && usingLiveGps) AccentSosRed else RefBlue,
                    cornerRadius = 18.dp,
                    modifier = Modifier.testTag("ts_ap_location_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    usingLiveGps && !isDeviceGpsOn -> Icons.Rounded.GpsOff
                                    usingLiveGps -> Icons.Rounded.MyLocation
                                    else -> Icons.Rounded.LocationCity
                                },
                                contentDescription = null,
                                tint = if (usingLiveGps && !isDeviceGpsOn) AccentSosRed else RefBlue
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        !usingLiveGps -> "Selected TS / AP Area"
                                        hasReceivedRealGpsFix -> "Live GPS Locked Location"
                                        !hasLocationPermission -> "Location Permission Required"
                                        !isDeviceGpsOn -> "Device GPS is OFF"
                                        else -> "Searching High-Accuracy GPS..."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (hasReceivedRealGpsFix) SurakshaGreenDark else RefBlueDark
                                )
                                Text(
                                    text = detectedPlaceTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                            }
                            if (isScanningLive) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                    color = RefBlue
                                )
                            }
                        }

                        Text(
                            text = String.format(
                                Locale.US,
                                "Nearest District: %s • Coords: %.4f, %.4f",
                                nearestDistrict.name,
                                activeLat,
                                activeLng
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )

                        if (usingLiveGps && !isDeviceGpsOn) {
                            Surface(
                                color = SurakshaOrangeSoft,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            )
                                        }
                                    }
                            ) {
                                Text(
                                    text = "Phone Location/GPS OFF undi. Tap here to Turn ON GPS OR pick your area below (e.g. Laxmidevipalli).",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = SurakshaOrangeDark,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    usingLiveGps = true
                                    isDeviceGpsOn = SafetyLocationHelper.isDeviceLocationEnabled(context)
                                    if (SafetyLocationHelper.hasLocationPermission(context)) {
                                        val client = LocationServices.getFusedLocationProviderClient(context)
                                        runCatching {
                                            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                                                .addOnSuccessListener { loc ->
                                                    if (loc != null && SafetyLocationHelper.isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                                                        applyLiveGpsCoordinate(loc.latitude, loc.longitude)
                                                    } else {
                                                        triggerNearbyScan(activeLat, activeLng, force = true)
                                                    }
                                                }
                                        }
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RefBlue,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("use_live_gps_btn")
                            ) {
                                Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Refresh GPS", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            OutlinedButton(
                                onClick = { showDistrictPicker = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RefBlueBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = RefBlueSoft,
                                    contentColor = RefBlueDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("select_district_btn")
                            ) {
                                Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Change Area", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // 2. 1-Tap Universal & TS/AP Helplines Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1-Tap All TS & AP Emergency Numbers",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TsApEmergencyCatalog.quickEmergencyNumbers.forEach { quick ->
                            QuickDialEmergencyTile(
                                item = quick,
                                onClick = {
                                    SafetyLocationHelper.launchDialIntent(context, quick.number)
                                }
                            )
                        }
                    }
                }
            }

            // 3. Search Bar + State Filter + Category Filter
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search city, district, hospital, police, ACB...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ts_ap_emergency_search")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmergencyStateFilter.entries.forEach { stateFilter ->
                            val isSelected = selectedStateFilter == stateFilter
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStateFilter = stateFilter },
                                label = {
                                    Text(
                                        text = stateFilter.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SurakshaGreen,
                                    selectedLabelColor = PureWhite,
                                    containerColor = PureWhite,
                                    labelColor = InkPrimary
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmergencyServiceCategory.entries.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            val catColor = categoryAccentColor(cat)
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = catColor,
                                    selectedLabelColor = PureWhite,
                                    containerColor = PureWhite,
                                    labelColor = InkPrimary
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("cat_chip_${cat.name.lowercase(Locale.US)}")
                            )
                        }
                    }
                }
            }

            // 4. Section Count Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nearby Contacts (${rankedDirectory.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    if (liveOsmEntries.isNotEmpty()) {
                        Surface(
                            color = SurakshaGreenSoft,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, SurakshaGreenBorder)
                        ) {
                            Text(
                                text = "${liveOsmEntries.size} Live GPS Places",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SurakshaGreenDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 5. Ranked Directory Cards
            if (rankedDirectory.isEmpty()) {
                item {
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(32.dp))
                            Text(
                                text = "No matching contacts found. Try clearing filters or tap 112/100/108 above.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }
                }
            } else {
                items(rankedDirectory, key = { it.id }) { entry ->
                    EmergencyDirectoryCard(
                        entry = entry,
                        onCall = { number ->
                            SafetyLocationHelper.launchDialIntent(context, number)
                        },
                        onOpenMap = {
                            SafetyLocationHelper.openOpenStreetMap(context, entry.latitude, entry.longitude)
                        }
                    )
                }
            }
        }
    }

    if (showDistrictPicker) {
        DistrictSelectorDialog(
            locations = TsApEmergencyCatalog.allSelectableLocations,
            onDismiss = { showDistrictPicker = false },
            onSelectLocation = { loc ->
                showDistrictPicker = false
                usingLiveGps = false
                hasReceivedRealGpsFix = false
                SafetyLocationHelper.updateFreshCoordinates(loc.latitude, loc.longitude)
                activeLat = loc.latitude
                activeLng = loc.longitude
                detectedPlaceTitle = loc.name
                selectedStateFilter = loc.state
                triggerNearbyScan(loc.latitude, loc.longitude, force = true)
            }
        )
    }
}

@Composable
private fun QuickDialEmergencyTile(
    item: EmergencyHelplineQuickItem,
    onClick: () -> Unit
) {
    val accent = categoryAccentColor(item.category)
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(114.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("quick_dial_${item.number}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = item.number,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitleTe,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansTeluguFamily),
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmergencyDirectoryCard(
    entry: EmergencyDirectoryEntry,
    onCall: (String) -> Unit,
    onOpenMap: () -> Unit
) {
    val accent = categoryAccentColor(entry.category)
    val icon = categoryIcon(entry.category)

    AccentLeftBorderCard(
        accentColor = accent,
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = "${entry.district} • ${entry.state.label.substringBefore(" (")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = if (entry.isLiveGpsResult) SurakshaGreenSoft else RefBlueSoft,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f km", entry.distanceKm),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (entry.isLiveGpsResult) SurakshaGreenDark else RefBlueDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (entry.isLiveGpsResult) {
                        Text(
                            text = "LIVE GPS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SurakshaGreenDark
                        )
                    }
                }
            }

            Text(
                text = entry.addressOrArea,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onCall(entry.primaryNumber) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = PureWhite),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("call_${entry.id}")
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Call ${entry.primaryNumber}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (entry.secondaryNumber.isNotBlank() && entry.secondaryNumber != entry.primaryNumber) {
                    OutlinedButton(
                        onClick = { onCall(entry.secondaryNumber) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(entry.secondaryNumber, maxLines = 1)
                    }
                }

                OutlinedButton(
                    onClick = onOpenMap,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RefBlueBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = RefBlueSoft,
                        contentColor = RefBlueDark
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = "Open Map", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DistrictSelectorDialog(
    locations: List<TsApDistrictLocation>,
    onDismiss: () -> Unit,
    onSelectLocation: (TsApDistrictLocation) -> Unit
) {
    var filterQuery by remember { mutableStateOf("") }
    var stateTab by remember { mutableStateOf(EmergencyStateFilter.ALL) }
    var onlineMatches by remember { mutableStateOf<List<TsApDistrictLocation>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }

    LaunchedEffect(filterQuery) {
        val q = filterQuery.trim()
        if (q.length < 3) {
            onlineMatches = emptyList()
            isSearchingOnline = false
            return@LaunchedEffect
        }
        delay(450L)
        isSearchingOnline = true
        onlineMatches = LiveOsmEmergencyScanner.searchPlacesInTsAp(q)
        isSearchingOnline = false
    }

    val filtered = remember(locations, onlineMatches, filterQuery, stateTab) {
        val q = filterQuery.trim().lowercase(Locale.US)
        val localFiltered = locations.filter { dist ->
            val stateOk = stateTab == EmergencyStateFilter.ALL || dist.state == stateTab
            val queryOk = q.isEmpty() || dist.name.lowercase(Locale.US).contains(q)
            stateOk && queryOk
        }
        (localFiltered + onlineMatches).distinctBy { it.name.lowercase(Locale.US) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Select Town / Village / District",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    label = { Text("Type village/town (e.g. Laxmidevipalli)") },
                    singleLine = true,
                    trailingIcon = {
                        if (isSearchingOnline) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EmergencyStateFilter.entries.forEach { st ->
                        FilterChip(
                            selected = stateTab == st,
                            onClick = { stateTab = st },
                            label = { Text(st.label, maxLines = 1) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    items(filtered, key = { it.id }) { dist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLocation(dist) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dist.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (dist.state == EmergencyStateFilter.TELANGANA) "TS" else "AP",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (dist.state == EmergencyStateFilter.TELANGANA) SurakshaGreenDark else RefBlueDark
                            )
                        }
                        HorizontalDivider(color = RefBlueBorder.copy(alpha = 0.5f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

private fun categoryAccentColor(category: EmergencyServiceCategory): Color = when (category) {
    EmergencyServiceCategory.ALL -> RefBlue
    EmergencyServiceCategory.HOSPITAL -> SurakshaGreenDark
    EmergencyServiceCategory.POLICE -> RefBlueDark
    EmergencyServiceCategory.FIRE -> AccentSosRed
    EmergencyServiceCategory.ACB -> SurakshaOrangeDark
    EmergencyServiceCategory.HELPLINE -> RefCoralRed
    EmergencyServiceCategory.EXTRA -> AccentTipsTealDark
}

private fun categoryIcon(category: EmergencyServiceCategory): ImageVector = when (category) {
    EmergencyServiceCategory.ALL -> Icons.Rounded.Shield
    EmergencyServiceCategory.HOSPITAL -> Icons.Rounded.LocalHospital
    EmergencyServiceCategory.POLICE -> Icons.Rounded.LocalPolice
    EmergencyServiceCategory.FIRE -> Icons.Rounded.LocalFireDepartment
    EmergencyServiceCategory.ACB -> Icons.Rounded.Policy
    EmergencyServiceCategory.HELPLINE -> Icons.Rounded.SupportAgent
    EmergencyServiceCategory.EXTRA -> Icons.Rounded.Shield
}
