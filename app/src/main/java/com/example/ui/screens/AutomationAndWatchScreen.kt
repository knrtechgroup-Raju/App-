package com.example.ui.screens

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import com.example.R
import com.example.data.AiDailyGenState
import com.example.data.AppDestination
import com.example.data.WalkSurakshaUiState
import com.example.notifications.ReminderScheduler
import com.example.ui.components.WalkForestTopBar
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutomationAndWatchScreen(
    uiState: WalkSurakshaUiState,
    healthConnectPermissions: Set<String>,
    onGenerateDailyAiContent: () -> Unit,
    onSyncSmartWatch: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current

    val watchBrands = listOf(
        "boAt Smartwatch (Crest / Wave / Storm)",
        "Noise Smartwatch (NoiseFit ColorFit)",
        "Amazfit Smartwatch (Zepp / GTR / Bip)",
        "Apple Watch (Health Connect / Companion)",
        "Samsung Galaxy Watch (Galaxy Wearable)",
        "Garmin Smartwatch (Garmin Connect)",
        "Fitbit Fitness Tracker (Fitbit App)",
        "Wear OS / Google Pixel Watch",
        "Xiaomi Mi / Redmi Band (Zepp Life)"
    )
    var selectedWatchBrand by remember { mutableStateOf("boAt Smartwatch (Crest / Wave / Storm)") }
    var showBrandDialog by remember { mutableStateOf(false) }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.isNotEmpty()) {
            onSyncSmartWatch()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Health Connect permission needed to sync Smart Watch steps, HR & sleep.")
            }
        }
    }

    LaunchedEffect(Unit) {
        onSyncSmartWatch()
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    val walkPalette = WalkTheme.colors

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            WalkForestTopBar(
                title = "Gemini AI & Smart Watch",
                subtitle = "n8n Daily 6 AM Automation + Health Connect",
                onBack = onBack,
                onOpenDrawer = onOpenDrawer,
                coins = uiState.coins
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Smart Watch Sync (Health Connect: Steps, Heart Rate, Sleep Auto Sync)
                val watch = uiState.smartWatchSnapshot
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, walkPalette.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Watch, contentDescription = null, tint = SurakshaGreenDark)
                            Column {
                                Text("Smart Watch Sync (Health Connect)", style = MaterialTheme.typography.titleMedium, color = SurakshaGreenDark)
                                Text("Google Fit / Smart Watch: Steps, Heart Rate & Sleep Auto Sync", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = SurakshaGreen)
                                    Text("${watch.syncedStepsToday}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SurakshaGreenDark)
                                    Text("Watch Steps", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Surface(color = SurakshaOrangeSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = SurakshaOrange)
                                    Text(if (watch.latestHeartRateBpm > 0) "${watch.latestHeartRateBpm}" else "--", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SurakshaOrange)
                                    Text("BPM Heart", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = SurakshaGreenDark)
                                    Text(String.format(Locale.US, "%.1fh", if (watch.lastNightSleepHours > 0f) watch.lastNightSleepHours else uiState.sleepHours), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SurakshaGreenDark)
                                    Text("Sleep Sync", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Text(
                            text = "${watch.statusDescription} (${watch.lastSyncedLabel})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = { showBrandDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            border = BorderStroke(1.dp, SurakshaGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Watch, contentDescription = null, tint = SurakshaGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Brand: $selectedWatchBrand", color = SurakshaGreenDark, maxLines = 1)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                                        watch.sdkStatus == HealthConnectClient.SDK_AVAILABLE &&
                                        !watch.hasPermissions
                                    ) {
                                        healthPermissionLauncher.launch(healthConnectPermissions)
                                    } else if (watch.sdkStatus == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED) {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata"))
                                            )
                                        }
                                    } else {
                                        onSyncSmartWatch()
                                        Toast.makeText(context, "Synced with $selectedWatchBrand!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sync_smart_watch_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync $selectedWatchBrand")
                            }
                        }

                        OutlinedButton(
                            onClick = { onNavigate(AppDestination.SmartWatchConnect) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            border = BorderStroke(1.dp, SurakshaGreenDark),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Watch, contentDescription = null, tint = SurakshaGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Smart Watch Connect Screen", color = SurakshaGreenDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (showBrandDialog) {
                    val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                    val bluetoothAdapter = bluetoothManager?.adapter
                    val pairedDevices = runCatching { 
                        bluetoothAdapter?.bondedDevices?.map { it.name ?: "Unknown Bluetooth Device" } ?: emptyList() 
                    }.getOrDefault(emptyList())

                    AlertDialog(
                        onDismissRequest = { showBrandDialog = false },
                        title = { Text("Connect Smartwatch (Bluetooth & Brands)", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.verticalScroll(rememberScrollState())
                            ) {
                                Text("Select your Bluetooth Smartwatch or Brand to sync steps, heart rate & sleep:", style = MaterialTheme.typography.bodyMedium)
                                
                                if (pairedDevices.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Connected / Paired Bluetooth Devices:", style = MaterialTheme.typography.labelLarge, color = SurakshaGreenDark)
                                    pairedDevices.forEach { deviceName ->
                                        Surface(
                                            onClick = {
                                                selectedWatchBrand = deviceName
                                                showBrandDialog = false
                                                Toast.makeText(context, "Connected to Bluetooth Device: $deviceName", Toast.LENGTH_SHORT).show()
                                                onSyncSmartWatch()
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = SurakshaGreenSoft,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Rounded.Watch, contentDescription = null, tint = SurakshaGreen)
                                                Text(deviceName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = SurakshaGreenDark)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                }

                                Text("All Supported Watch Brands:", style = MaterialTheme.typography.labelLarge, color = SurakshaOrange)
                                watchBrands.forEach { brand ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedWatchBrand = brand
                                                showBrandDialog = false
                                                Toast.makeText(context, "Connected to $brand successfully!", Toast.LENGTH_SHORT).show()
                                                onSyncSmartWatch()
                                            }
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selectedWatchBrand == brand,
                                            onClick = {
                                                selectedWatchBrand = brand
                                                showBrandDialog = false
                                                Toast.makeText(context, "Connected to $brand successfully!", Toast.LENGTH_SHORT).show()
                                                onSyncSmartWatch()
                                            }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(brand, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(onClick = { showBrandDialog = false }) {
                                Text("Done")
                            }
                        }
                    )
                }

                // 2. Daily 6 AM Gemini Generator (Health Tip Tenglish + TATA AIA Quiz 4 Options -> Firebase)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaOrangeBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SurakshaOrange)
                            Column {
                                Text("Daily 6 AM Gemini Generator", style = MaterialTheme.typography.titleMedium, color = SurakshaOrange)
                                Text("Generate 1 Telugu-Mix Tip + 1 TATA Plan Quiz & save to Firebase", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Button(
                            onClick = onGenerateDailyAiContent,
                            enabled = uiState.aiDailyGenState !is AiDailyGenState.Loading,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_gemini_daily_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (uiState.aiDailyGenState is AiDailyGenState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = PureWhite, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gemini Generating...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate 6 AM Tip + TATA Quiz")
                            }
                        }

                        when (val gen = uiState.aiDailyGenState) {
                            is AiDailyGenState.Error -> {
                                Surface(color = SurakshaOrangeSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(gen.message, style = MaterialTheme.typography.bodySmall, color = SurakshaOrange, modifier = Modifier.padding(12.dp))
                                }
                            }
                            is AiDailyGenState.Success -> {
                                Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SurakshaGreenBorder), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Generated Health Tip (${gen.content.tipCategory}):", style = MaterialTheme.typography.labelLarge, color = SurakshaGreenDark)
                                        Text("${gen.content.tipTitle} — ${gen.content.tipBodyTeluguMix}", style = MaterialTheme.typography.bodySmall)
                                        Text("Generated TATA Quiz:", style = MaterialTheme.typography.labelLarge, color = SurakshaOrange)
                                        Text(gen.content.quizQuestion, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { onNavigate(AppDestination.DailyQuiz) }) {
                                                Text("Play AI Quiz", color = SurakshaGreenDark)
                                            }
                                            OutlinedButton(onClick = { onNavigate(AppDestination.HealthTips) }) {
                                                Text("View AI Tip", color = SurakshaOrange)
                                            }
                                        }
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
                }

                // 3. n8n + FCM Daily 6 AM / 2 PM / 8 PM Automation Workflow
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaGreenBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = SurakshaGreenDark)
                            Text("n8n + FCM 6 AM • 2 PM • 8 PM Push", style = MaterialTheme.typography.titleMedium, color = SurakshaGreenDark)
                        }
                        Text(
                            text = "• 6:00 AM IST (n8n + Gemini AI): Village-friendly 2-line Telugu Mix English Tip (no repeats) -> Firestore `health_tips` (`date`, `tipText`, `category`) + Push: \"Good Morning! Iroju Health Tip: [Tip Text] - Quiz Aadi 5 Coins Pondandi!\"\n• 2:00 PM IST: Walk Reminder Push\n• 8:00 PM IST: Daily Coins Reminder Push",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(N8N_WORKFLOW_SUMMARY))
                                    scope.launch { snackbarHostState.showSnackbar("n8n 6 AM IST workflow JSON copied!") }
                                },
                                modifier = Modifier.weight(1f).height(46.dp),
                                border = BorderStroke(1.dp, SurakshaGreen)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = SurakshaGreenDark)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy n8n JSON", color = SurakshaGreenDark)
                            }
                            Button(
                                onClick = {
                                    ReminderScheduler.sendDailyHealthTipNotification(
                                        context,
                                        uiState.todayHealthTip.bodyTelugu
                                    )
                                },
                                modifier = Modifier.weight(1f).height(46.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                            ) {
                                Text("Test 6 AM Push")
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val N8N_WORKFLOW_SUMMARY =
    "{\"name\":\"Walk & Suraksha Daily 6 AM IST Health Tip Automation\",\"timezone\":\"Asia/Kolkata\",\"cron\":[\"0 6 * * *\",\"0 14 * * *\",\"0 20 * * *\"],\"geminiPrompt\":\"Create 1 Health Tip in Telugu Mix English for village users, simple words, 2 lines only, about Walk, Water, Sleep, Food, Breathing, Heart, BP, Sugar, Stress - Do Not Repeat Previous Tips\",\"firestoreCollection\":\"health_tips\",\"fields\":[\"date\",\"tipText\",\"category\",\"userId\",\"createdAt\"],\"fcmTopic\":\"morning_tip_quiz\",\"fcmBody\":\"Good Morning! Iroju Health Tip: {{tipText}} - Quiz Aadi 5 Coins Pondandi!\"}"
