package com.example.ui.screens

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppDestination
import com.example.data.SmartWatchConnectUiState
import com.example.data.SmartWatchDeviceItem
import com.example.data.WatchConnectionStatus
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun SmartWatchConnectScreen(
    watchState: SmartWatchConnectUiState,
    statusBannerMessage: String? = null,
    onToggleBluetooth: (Boolean) -> Unit,
    onSearchDevices: () -> Unit,
    onConnectDevice: (SmartWatchDeviceItem) -> Unit,
    onDisconnectDevice: () -> Unit,
    onReconnectDevice: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onToggleSleepTracking: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onDismissBanner: () -> Unit = {},
    onNavigate: (AppDestination) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showHelpDialog by remember { mutableStateOf(false) }
    var showViewAllDialog by remember { mutableStateOf(false) }
    var pendingBluetoothAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val bluetoothEnableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val isNowOn = runCatching { bm?.adapter?.isEnabled == true }.getOrDefault(true)
        onToggleBluetooth(isNowOn)
        pendingBluetoothAction?.invoke()
        pendingBluetoothAction = null
    }

    val bluetoothPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        if (allGranted) {
            pendingBluetoothAction?.invoke()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Bluetooth nearby permission lets WalkSuraksha discover paired watches automatically.")
            }
            pendingBluetoothAction?.invoke()
        }
        pendingBluetoothAction = null
    }

    fun runWithBluetoothPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val needed = arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
            val missing = needed.filter {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isNotEmpty()) {
                pendingBluetoothAction = action
                bluetoothPermissionsLauncher.launch(missing.toTypedArray())
                return
            }
        }
        action()
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    val isDisconnected = watchState.connectionStatus == WatchConnectionStatus.DISCONNECTED

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            SmartWatchActivityBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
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
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Bar: Back arrow + "Smart Watch Connect" / "Sync. Track. Stay Healthy." + Help icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = PureWhite,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("smart_watch_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Smart Watch Connect",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Sync. Track. Stay Healthy.",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = LimeAccent,
                                maxLines = 1
                            )
                        }

                        Surface(
                            onClick = { showHelpDialog = true },
                            shape = CircleShape,
                            color = Color(0xFF14563B),
                            border = BorderStroke(1.2.dp, PureWhite.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("smart_watch_help_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = "Smart Watch Help",
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // 1. Bluetooth Card - Light Green Border
                    BluetoothStatusBannerCard(
                        bluetoothEnabled = watchState.bluetoothEnabled,
                        isDisconnected = isDisconnected,
                        onToggleBluetooth = { turnOn ->
                            if (turnOn) {
                                runWithBluetoothPermission {
                                    val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                                    val adapter = bm?.adapter
                                    if (adapter != null && !adapter.isEnabled) {
                                        runCatching {
                                            bluetoothEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                                        }.onFailure {
                                            onToggleBluetooth(true)
                                        }
                                    } else {
                                        onToggleBluetooth(true)
                                    }
                                }
                            } else {
                                onToggleBluetooth(false)
                            }
                        },
                        onReconnectTap = {
                            runWithBluetoothPermission { onReconnectDevice() }
                        }
                    )

                    // 2. Hero Card - Dark Green Gradient with Animated Watch Connection
                    SmartWatchHeroConnectionCard(
                        watchState = watchState,
                        onSearchDevicesClick = {
                            runWithBluetoothPermission { onSearchDevices() }
                        },
                        onReconnectClick = {
                            runWithBluetoothPermission { onReconnectDevice() }
                        }
                    )

                    // 3. Select Your Watch Horizontal Scroll (WalkBand Pro, FitWatch X2, Amazfit GTS)
                    SelectYourWatchCarousel(
                        devices = watchState.nearbyDevices,
                        selectedWatchId = watchState.selectedWatchId,
                        connectionStatus = watchState.connectionStatus,
                        pairingWatchId = watchState.pairingWatchId,
                        onConnectDevice = { device ->
                            runWithBluetoothPermission { onConnectDevice(device) }
                        },
                        onDisconnectDevice = onDisconnectDevice,
                        onViewAllClick = { showViewAllDialog = true }
                    )

                    // 4. Sync Data Card + Auto Sync Toggle + Sleep Tracking Toggle
                    SyncDataChecklistCard(
                        watchState = watchState,
                        onToggleAutoSync = onToggleAutoSync,
                        onToggleSleepTracking = onToggleSleepTracking,
                        onManualSyncTap = onSyncNow
                    )

                    // 5. Big Lime Green Gradient CTA Button: "Connect Smart Watch ->" with Link icon
                    val ctaShape = RoundedCornerShape(18.dp)
                    Surface(
                        shape = ctaShape,
                        shadowElevation = 6.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(ctaShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LimeAccent, LimeBright, Color(0xFF63C644))
                                )
                            )
                            .clickable {
                                runWithBluetoothPermission {
                                    if (isDisconnected) {
                                        onReconnectDevice()
                                    } else {
                                        onSyncNow()
                                    }
                                }
                            }
                            .testTag("connect_smart_watch_cta_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = ForestGreenDeep,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDisconnected) "Reconnect Smart Watch" else "Connect Smart Watch",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ForestGreenDeep
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = ForestGreenDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Below Button: Shield icon + "Your data stays private & secure"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "Private and Secure",
                            tint = LimeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Your data stays private & secure",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFD0ECDB)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Smart Watch Auto-Sync Guide",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. Turn ON Bluetooth and tap 'Search for Devices' to discover nearby WalkBand, FitWatch, Amazfit, Noise, or boAt watches.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    Text(
                        text = "2. Once connected, WalkSuraksha syncs your Steps, Heart Rate, Sleep, and Calories every 10 minutes automatically to Firebase.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    Text(
                        text = "3. If your watch disconnects, a red 'Watch Disconnected - Tap to Reconnect' banner appears so you can pair again with one tap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite)
                ) {
                    Text("Got It")
                }
            }
        )
    }

    if (showViewAllDialog) {
        AlertDialog(
            onDismissRequest = { showViewAllDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "All Compatible Wearables",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    watchState.nearbyDevices.forEach { dev ->
                        val isConnected = dev.id == watchState.selectedWatchId &&
                            watchState.connectionStatus == WatchConnectionStatus.CONNECTED
                        Surface(
                            onClick = {
                                showViewAllDialog = false
                                runWithBluetoothPermission { onConnectDevice(dev) }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isConnected) Color(0xFFEAF8EC) else Color(0xFFF7FAF8),
                            border = BorderStroke(
                                1.dp,
                                if (isConnected) Color(0xFF42BE52) else Color(0xFFDCE6DF)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bluetooth,
                                    contentDescription = null,
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dev.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = dev.bluetoothVersion,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                                Text(
                                    text = if (isConnected) "Connected ✓" else "Connect",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isConnected) Color(0xFF288E36) else ForestGreenDeep
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showViewAllDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite)
                ) {
                    Text("Close")
                }
            }
        )
    }
}
